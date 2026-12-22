package com.recall.reminders.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateFormatters {
    private val timeFormat get() = SimpleDateFormat("h:mm a", Locale.getDefault())
    private val dayMonthFormat get() = SimpleDateFormat("MMM d", Locale.getDefault())
    private val weekdayFormat get() = SimpleDateFormat("EEEE", Locale.getDefault())
    private val shortWeekdayFormat get() = SimpleDateFormat("EEE", Locale.getDefault())
    private val fullDateFormat get() = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val monthYearFormat get() = SimpleDateFormat("MMMM yyyy", Locale.getDefault())

    fun startOfDay(millis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun endOfDay(millis: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun isSameDay(a: Long, b: Long): Boolean = startOfDay(a) == startOfDay(b)

    fun isToday(millis: Long): Boolean = isSameDay(millis, System.currentTimeMillis())

    fun isTomorrow(millis: Long): Boolean {
        val tmr = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        return isSameDay(millis, tmr)
    }

    fun isYesterday(millis: Long): Boolean {
        val y = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }.timeInMillis
        return isSameDay(millis, y)
    }

    fun isOverdue(dueMillis: Long?, hasTime: Boolean, isCompleted: Boolean): Boolean {
        if (dueMillis == null || isCompleted) return false
        val now = System.currentTimeMillis()
        return if (hasTime) {
            dueMillis < now
        } else {
            endOfDay(dueMillis) < now
        }
    }

    fun formatDueLabel(dueMillis: Long, hasTime: Boolean): String {
        val date = Date(dueMillis)
        val dayLabel = when {
            isToday(dueMillis) -> "Today"
            isTomorrow(dueMillis) -> "Tomorrow"
            isYesterday(dueMillis) -> "Yesterday"
            else -> {
                val now = System.currentTimeMillis()
                val diffDays = ((startOfDay(dueMillis) - startOfDay(now)) / 86_400_000L)
                if (diffDays in 2..6) weekdayFormat.format(date) else fullDateFormat.format(date)
            }
        }
        return if (hasTime) "$dayLabel, ${timeFormat.format(date)}" else dayLabel
    }

    fun formatTime(millis: Long): String = timeFormat.format(Date(millis))
    fun formatHourMinute(hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
        }
        return timeFormat.format(cal.time)
    }

    fun formatDayMonth(millis: Long): String = dayMonthFormat.format(Date(millis))
    fun formatShortWeekday(millis: Long): String = shortWeekdayFormat.format(Date(millis))
    fun formatMonthYear(millis: Long): String = monthYearFormat.format(Date(millis))

    fun formatDuration(minutes: Int): String {
        if (minutes <= 0) return ""
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    fun presetMillis(dayOffset: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun nextMondayMillis(hour: Int = 9, minute: Int = 0): Long {
        return Calendar.getInstance().apply {
            do {
                add(Calendar.DAY_OF_YEAR, 1)
            } while (get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun greetingForHour(): String {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (h) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
