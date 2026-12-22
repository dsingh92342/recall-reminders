package com.recall.reminders.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.recall.reminders.data.ReminderEntity
import com.recall.reminders.data.UserSettings
import java.util.Calendar

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun ensureChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Time-sensitive reminders and alerts"
            enableVibration(true)
            setShowBadge(true)
        }

        val urgentChannel = NotificationChannel(
            CHANNEL_URGENT,
            "Urgent Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Critical executive and client deadlines"
            enableVibration(true)
            setShowBadge(true)
        }

        val briefChannel = NotificationChannel(
            CHANNEL_BRIEF,
            "Morning Executive Brief",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily morning summary of overdue and today's priorities"
        }

        manager.createNotificationChannels(listOf(reminderChannel, urgentChannel, briefChannel))
    }

    fun scheduleReminder(reminder: ReminderEntity) {
        val due = reminder.effectiveDueMillis ?: return
        if (reminder.isCompleted) {
            cancelReminder(reminder.id)
            return
        }

        val now = System.currentTimeMillis()
        // Schedule main alert
        if (due > now) {
            scheduleAlarm(
                requestCode = mainRequestCode(reminder.id),
                triggerMillis = due,
                intent = Intent(context, ReminderReceiver::class.java).apply {
                    action = ACTION_FIRE_REMINDER
                    putExtra(EXTRA_REMINDER_ID, reminder.id)
                    putExtra(EXTRA_TITLE, reminder.title)
                    putExtra(EXTRA_NOTES, reminder.notes)
                    putExtra(EXTRA_CLIENT, reminder.clientName)
                    putExtra(EXTRA_URGENT, reminder.priority.level >= 3)
                    putExtra(EXTRA_IS_EARLY, false)
                }
            )
        }

        // Schedule optional early pre-alert
        val earlyMin = reminder.earlyAlertMinutes
        if (earlyMin > 0) {
            val earlyTrigger = due - earlyMin * 60_000L
            if (earlyTrigger > now) {
                scheduleAlarm(
                    requestCode = earlyRequestCode(reminder.id),
                    triggerMillis = earlyTrigger,
                    intent = Intent(context, ReminderReceiver::class.java).apply {
                        action = ACTION_FIRE_REMINDER
                        putExtra(EXTRA_REMINDER_ID, reminder.id)
                        putExtra(EXTRA_TITLE, reminder.title)
                        putExtra(EXTRA_NOTES, "Coming up in ${formatEarly(earlyMin)}")
                        putExtra(EXTRA_CLIENT, reminder.clientName)
                        putExtra(EXTRA_URGENT, false)
                        putExtra(EXTRA_IS_EARLY, true)
                    }
                )
            }
        } else {
            cancelPendingIntent(earlyRequestCode(reminder.id))
        }
    }

    fun cancelReminder(reminderId: Long) {
        cancelPendingIntent(mainRequestCode(reminderId))
        cancelPendingIntent(earlyRequestCode(reminderId))
    }

    fun scheduleMorningBrief(settings: UserSettings) {
        if (!settings.morningBriefEnabled) {
            cancelPendingIntent(MORNING_BRIEF_REQUEST_CODE)
            return
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, settings.morningBriefHour)
            set(Calendar.MINUTE, settings.morningBriefMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_MORNING_BRIEF
        }
        val pi = PendingIntent.getBroadcast(
            context,
            MORNING_BRIEF_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        }
    }

    private fun scheduleAlarm(requestCode: Int, triggerMillis: Long, intent: Intent) {
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
            }
        }
    }

    private fun cancelPendingIntent(requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun mainRequestCode(id: Long): Int = (id * 2).toInt()
    private fun earlyRequestCode(id: Long): Int = (id * 2 + 1).toInt()

    private fun formatEarly(min: Int): String = when {
        min >= 1440 -> "${min / 1440} day"
        min >= 60 -> "${min / 60} hour"
        else -> "$min min"
    }

    companion object {
        const val CHANNEL_REMINDERS = "recall_reminders"
        const val CHANNEL_URGENT = "recall_urgent"
        const val CHANNEL_BRIEF = "recall_morning_brief"

        const val ACTION_FIRE_REMINDER = "com.recall.reminders.ACTION_FIRE_REMINDER"
        const val ACTION_COMPLETE = "com.recall.reminders.ACTION_COMPLETE"
        const val ACTION_SNOOZE_1H = "com.recall.reminders.ACTION_SNOOZE_1H"
        const val ACTION_SNOOZE_TOMORROW = "com.recall.reminders.ACTION_SNOOZE_TOMORROW"
        const val ACTION_MORNING_BRIEF = "com.recall.reminders.ACTION_MORNING_BRIEF"

        const val EXTRA_REMINDER_ID = "extra_reminder_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_NOTES = "extra_notes"
        const val EXTRA_CLIENT = "extra_client"
        const val EXTRA_URGENT = "extra_urgent"
        const val EXTRA_IS_EARLY = "extra_is_early"

        private const val MORNING_BRIEF_REQUEST_CODE = 900_001
    }
}
