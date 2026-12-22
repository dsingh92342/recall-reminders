package com.recall.reminders.notifications

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.recall.reminders.MainActivity
import com.recall.reminders.R
import com.recall.reminders.RecallApp
import com.recall.reminders.domain.DateFormatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? RecallApp ?: return
        val reminderId = intent.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        when (intent.action) {
            ReminderScheduler.ACTION_FIRE_REMINDER -> {
                if (reminderId <= 0) return
                if (!canPostNotifications(context)) return

                val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Reminder"
                val notes = intent.getStringExtra(ReminderScheduler.EXTRA_NOTES).orEmpty()
                val client = intent.getStringExtra(ReminderScheduler.EXTRA_CLIENT).orEmpty()
                val isUrgent = intent.getBooleanExtra(ReminderScheduler.EXTRA_URGENT, false)
                val isEarly = intent.getBooleanExtra(ReminderScheduler.EXTRA_IS_EARLY, false)

                val body = buildString {
                    if (client.isNotBlank()) append(client)
                    if (client.isNotBlank() && notes.isNotBlank()) append(" · ")
                    if (notes.isNotBlank()) append(notes)
                    if (isEmpty()) append("Tap to view or mark complete")
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                }
                val openPi = PendingIntent.getActivity(
                    context,
                    reminderId.toInt(),
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val completePi = PendingIntent.getBroadcast(
                    context,
                    (reminderId * 10 + 1).toInt(),
                    Intent(context, ReminderReceiver::class.java).apply {
                        action = ReminderScheduler.ACTION_COMPLETE
                        putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snooze1hPi = PendingIntent.getBroadcast(
                    context,
                    (reminderId * 10 + 2).toInt(),
                    Intent(context, ReminderReceiver::class.java).apply {
                        action = ReminderScheduler.ACTION_SNOOZE_1H
                        putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val snoozeTmrPi = PendingIntent.getBroadcast(
                    context,
                    (reminderId * 10 + 3).toInt(),
                    Intent(context, ReminderReceiver::class.java).apply {
                        action = ReminderScheduler.ACTION_SNOOZE_TOMORROW
                        putExtra(ReminderScheduler.EXTRA_REMINDER_ID, reminderId)
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val channelId = if (isUrgent) {
                    ReminderScheduler.CHANNEL_URGENT
                } else {
                    ReminderScheduler.CHANNEL_REMINDERS
                }

                val notification = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(if (isEarly) "Soon: $title" else title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(if (isUrgent) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_REMINDER)
                    .setAutoCancel(true)
                    .setContentIntent(openPi)
                    .addAction(0, "Complete", completePi)
                    .addAction(0, "+1 Hour", snooze1hPi)
                    .addAction(0, "Tomorrow", snoozeTmrPi)
                    .build()

                notificationManager.notify(reminderId.toInt(), notification)
            }

            ReminderScheduler.ACTION_COMPLETE -> {
                if (reminderId <= 0) return
                notificationManager.cancel(reminderId.toInt())
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        app.repository.toggleComplete(reminderId)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ReminderScheduler.ACTION_SNOOZE_1H -> {
                if (reminderId <= 0) return
                notificationManager.cancel(reminderId.toInt())
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val next = System.currentTimeMillis() + 3_600_000L
                        app.repository.snoozeReminder(reminderId, next)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ReminderScheduler.ACTION_SNOOZE_TOMORROW -> {
                if (reminderId <= 0) return
                notificationManager.cancel(reminderId.toInt())
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val settings = app.settingsStore.settings.value
                        val next = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, 1)
                            set(Calendar.HOUR_OF_DAY, settings.defaultAlertHour)
                            set(Calendar.MINUTE, settings.defaultAlertMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        app.repository.snoozeReminder(reminderId, next)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }

            ReminderScheduler.ACTION_MORNING_BRIEF -> {
                if (!canPostNotifications(context)) return
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val all = app.database.reminderDao().getPendingScheduled()
                        val now = System.currentTimeMillis()
                        val overdue = all.count { DateFormatters.isOverdue(it.effectiveDueMillis, it.hasTime, it.isCompleted) }
                        val today = all.count {
                            val d = it.effectiveDueMillis
                            d != null && DateFormatters.isToday(d) && !DateFormatters.isOverdue(d, it.hasTime, it.isCompleted)
                        }
                        if (overdue == 0 && today == 0) return@launch

                        val summary = buildString {
                            if (today > 0) append("$today due today")
                            if (today > 0 && overdue > 0) append(" · ")
                            if (overdue > 0) append("$overdue overdue needing attention")
                        }
                        val openIntent = Intent(context, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        val pi = PendingIntent.getActivity(
                            context,
                            900_002,
                            openIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_BRIEF)
                            .setSmallIcon(R.drawable.ic_launcher_foreground)
                            .setContentTitle("Your Morning Brief")
                            .setContentText(summary)
                            .setAutoCancel(true)
                            .setContentIntent(pi)
                            .build()
                        notificationManager.notify(900_002, notification)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
