package com.recall.reminders.domain

import com.recall.reminders.data.Priority
import com.recall.reminders.data.Recurrence
import com.recall.reminders.data.ReminderListEntity
import java.util.Calendar
import java.util.Locale

data class ParsedQuickInput(
    val cleanTitle: String,
    val dueAtMillis: Long? = null,
    val hasTime: Boolean = false,
    val priority: Priority = Priority.NONE,
    val recurrence: Recurrence = Recurrence.NONE,
    val matchedListId: Long? = null,
    val matchedListName: String? = null,
    val tags: List<String> = emptyList(),
    val isFlagged: Boolean = false,
    val estimatedMinutes: Int = 0
)

object NaturalLanguageParser {

    fun parse(
        raw: String,
        lists: List<ReminderListEntity>,
        defaultHour: Int = 9,
        defaultMinute: Int = 0
    ): ParsedQuickInput {
        if (raw.isBlank()) return ParsedQuickInput("")

        var working = " $raw "
        var priority = Priority.NONE
        var recurrence = Recurrence.NONE
        var isFlagged = false
        var matchedList: ReminderListEntity? = null
        val tags = mutableListOf<String>()
        var estimatedMinutes = 0

        // Priority tokens
        val priorityPatterns = listOf(
            Regex("""\s(!urgent|p0|asap)\b""", RegexOption.IGNORE_CASE) to Priority.URGENT,
            Regex("""\s(!high|p1|!!!)\b""", RegexOption.IGNORE_CASE) to Priority.HIGH,
            Regex("""\s(!med|!medium|p2|!!)\b""", RegexOption.IGNORE_CASE) to Priority.MEDIUM,
            Regex("""\s(!low|p3)\b""", RegexOption.IGNORE_CASE) to Priority.LOW
        )
        for ((regex, p) in priorityPatterns) {
            if (regex.containsMatchIn(working)) {
                priority = p
                working = regex.replace(working, " ")
                break
            }
        }

        // Flag token
        val flagRegex = Regex("""\s(#flag|!flag|\*flag)\b""", RegexOption.IGNORE_CASE)
        if (flagRegex.containsMatchIn(working)) {
            isFlagged = true
            working = flagRegex.replace(working, " ")
        }

        // Hashtags (match list name first, else tag)
        val hashRegex = Regex("""\s#([A-Za-z0-9_-]+)""")
        hashRegex.findAll(working).toList().forEach { match ->
            val token = match.groupValues[1]
            val foundList = lists.find {
                it.name.equals(token, ignoreCase = true) ||
                    it.name.replace(" ", "").equals(token, ignoreCase = true) ||
                    it.name.startsWith(token, ignoreCase = true) && token.length >= 4
            }
            if (foundList != null && matchedList == null) {
                matchedList = foundList
            } else {
                tags.add(token.lowercase(Locale.getDefault()))
            }
        }
        working = hashRegex.replace(working, " ")

        // Duration: "for 30m", "for 1h", "~20m"
        val durRegex = Regex("""\s(?:for\s+|~)(\d+)\s*(m|min|mins|h|hr|hrs)\b""", RegexOption.IGNORE_CASE)
        durRegex.find(working)?.let { match ->
            val value = match.groupValues[1].toIntOrNull() ?: 0
            val unit = match.groupValues[2].lowercase(Locale.getDefault())
            estimatedMinutes = if (unit.startsWith("h")) value * 60 else value
            working = working.replaceRange(match.range, " ")
        }

        // Recurrence
        val recurrencePatterns = listOf(
            Regex("""\s(every\s+2\s+weeks|biweekly|bi-weekly)\b""", RegexOption.IGNORE_CASE) to Recurrence.BIWEEKLY,
            Regex("""\s(every\s+weekday|weekdays|mon-fri)\b""", RegexOption.IGNORE_CASE) to Recurrence.WEEKDAYS,
            Regex("""\s(every\s+hour|hourly)\b""", RegexOption.IGNORE_CASE) to Recurrence.HOURLY,
            Regex("""\s(every\s+day|daily)\b""", RegexOption.IGNORE_CASE) to Recurrence.DAILY,
            Regex("""\s(every\s+week|weekly)\b""", RegexOption.IGNORE_CASE) to Recurrence.WEEKLY,
            Regex("""\s(every\s+month|monthly)\b""", RegexOption.IGNORE_CASE) to Recurrence.MONTHLY,
            Regex("""\s(every\s+year|yearly|annually)\b""", RegexOption.IGNORE_CASE) to Recurrence.YEARLY
        )
        for ((regex, rec) in recurrencePatterns) {
            if (regex.containsMatchIn(working)) {
                recurrence = rec
                working = regex.replace(working, " ")
                break
            }
        }

        // Date parsing
        val nowCal = Calendar.getInstance()
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        var hasDate = false
        var hasTime = false

        // Relative "in X mins/hours/days"
        val relRegex = Regex("""\sin\s+(\d+)\s*(m|min|mins|minute|minutes|h|hr|hrs|hour|hours|d|day|days)\b""", RegexOption.IGNORE_CASE)
        relRegex.find(working)?.let { match ->
            val amount = match.groupValues[1].toIntOrNull() ?: 0
            val unit = match.groupValues[2].lowercase(Locale.getDefault())
            when {
                unit.startsWith("m") -> {
                    targetCal.add(Calendar.MINUTE, amount)
                    hasDate = true
                    hasTime = true
                }
                unit.startsWith("h") -> {
                    targetCal.add(Calendar.HOUR_OF_DAY, amount)
                    hasDate = true
                    hasTime = true
                }
                unit.startsWith("d") -> {
                    targetCal.add(Calendar.DAY_OF_YEAR, amount)
                    hasDate = true
                }
            }
            working = working.replaceRange(match.range, " ")
        }

        if (!hasDate) {
            val todayRegex = Regex("""\s(today|tod)\b""", RegexOption.IGNORE_CASE)
            val tonightRegex = Regex("""\s(tonight)\b""", RegexOption.IGNORE_CASE)
            val tomorrowRegex = Regex("""\s(tomorrow|tmr|tmrw)\b""", RegexOption.IGNORE_CASE)
            val nextWeekRegex = Regex("""\s(next\s+week)\b""", RegexOption.IGNORE_CASE)
            val eowRegex = Regex("""\s(eow|end\s+of\s+week)\b""", RegexOption.IGNORE_CASE)
            val weekdayRegex = Regex("""\s(?:on\s+|next\s+)?(monday|mon|tuesday|tue|tues|wednesday|wed|thursday|thu|thur|thurs|friday|fri|saturday|sat|sunday|sun)\b""", RegexOption.IGNORE_CASE)

            when {
                tonightRegex.containsMatchIn(working) -> {
                    targetCal.set(Calendar.HOUR_OF_DAY, 20)
                    targetCal.set(Calendar.MINUTE, 0)
                    hasDate = true
                    hasTime = true
                    working = tonightRegex.replace(working, " ")
                }
                todayRegex.containsMatchIn(working) -> {
                    hasDate = true
                    working = todayRegex.replace(working, " ")
                }
                tomorrowRegex.containsMatchIn(working) -> {
                    targetCal.add(Calendar.DAY_OF_YEAR, 1)
                    hasDate = true
                    working = tomorrowRegex.replace(working, " ")
                }
                nextWeekRegex.containsMatchIn(working) -> {
                    targetCal.add(Calendar.DAY_OF_YEAR, 7)
                    hasDate = true
                    working = nextWeekRegex.replace(working, " ")
                }
                eowRegex.containsMatchIn(working) -> {
                    advanceToWeekday(targetCal, Calendar.FRIDAY)
                    hasDate = true
                    working = eowRegex.replace(working, " ")
                }
                weekdayRegex.containsMatchIn(working) -> {
                    val m = weekdayRegex.find(working)!!
                    val dayStr = m.groupValues[1].lowercase(Locale.getDefault())
                    val targetDay = when {
                        dayStr.startsWith("mon") -> Calendar.MONDAY
                        dayStr.startsWith("tue") -> Calendar.TUESDAY
                        dayStr.startsWith("wed") -> Calendar.WEDNESDAY
                        dayStr.startsWith("thu") -> Calendar.THURSDAY
                        dayStr.startsWith("fri") -> Calendar.FRIDAY
                        dayStr.startsWith("sat") -> Calendar.SATURDAY
                        else -> Calendar.SUNDAY
                    }
                    advanceToWeekday(targetCal, targetDay)
                    hasDate = true
                    working = weekdayRegex.replace(working, " ")
                }
            }
        }

        // Explicit time parsing: "at 5:30pm", "5pm", "14:30"
        val timeRegex12 = Regex("""\s(?:at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)\b""", RegexOption.IGNORE_CASE)
        val timeRegex24 = Regex("""\s(?:at\s+)?([01]?\d|2[0-3]):([0-5]\d)\b""", RegexOption.IGNORE_CASE)
        val namedTimeRegex = Regex("""\s(?:this\s+)?(morning|noon|afternoon|evening|eod)\b""", RegexOption.IGNORE_CASE)

        val match12 = timeRegex12.find(working)
        val match24 = timeRegex24.find(working)
        val matchNamed = namedTimeRegex.find(working)

        when {
            match12 != null -> {
                var h = match12.groupValues[1].toIntOrNull() ?: 9
                val min = match12.groupValues[2].toIntOrNull() ?: 0
                val ampm = match12.groupValues[3].lowercase(Locale.getDefault())
                if (ampm == "pm" && h < 12) h += 12
                if (ampm == "am" && h == 12) h = 0
                targetCal.set(Calendar.HOUR_OF_DAY, h)
                targetCal.set(Calendar.MINUTE, min)
                hasTime = true
                if (!hasDate) {
                    hasDate = true
                    if (targetCal.timeInMillis <= nowCal.timeInMillis) {
                        targetCal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                working = working.replaceRange(match12.range, " ")
            }
            match24 != null -> {
                val h = match24.groupValues[1].toIntOrNull() ?: 9
                val min = match24.groupValues[2].toIntOrNull() ?: 0
                targetCal.set(Calendar.HOUR_OF_DAY, h)
                targetCal.set(Calendar.MINUTE, min)
                hasTime = true
                if (!hasDate) {
                    hasDate = true
                    if (targetCal.timeInMillis <= nowCal.timeInMillis) {
                        targetCal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                working = working.replaceRange(match24.range, " ")
            }
            matchNamed != null && !hasTime -> {
                val word = matchNamed.groupValues[1].lowercase(Locale.getDefault())
                val (h, min) = when (word) {
                    "morning" -> 9 to 0
                    "noon" -> 12 to 0
                    "afternoon" -> 14 to 0
                    "eod" -> 17 to 0
                    else -> 18 to 0
                }
                targetCal.set(Calendar.HOUR_OF_DAY, h)
                targetCal.set(Calendar.MINUTE, min)
                hasTime = true
                if (!hasDate) {
                    hasDate = true
                    if (targetCal.timeInMillis <= nowCal.timeInMillis) {
                        targetCal.add(Calendar.DAY_OF_YEAR, 1)
                    }
                }
                working = working.replaceRange(matchNamed.range, " ")
            }
        }

        if (hasDate && !hasTime) {
            targetCal.set(Calendar.HOUR_OF_DAY, defaultHour)
            targetCal.set(Calendar.MINUTE, defaultMinute)
        } else if (!hasDate && recurrence != Recurrence.NONE) {
            hasDate = true
            hasTime = true
            targetCal.set(Calendar.HOUR_OF_DAY, defaultHour)
            targetCal.set(Calendar.MINUTE, defaultMinute)
            if (targetCal.timeInMillis <= nowCal.timeInMillis) {
                targetCal.add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val cleaned = working.replace(Regex("""\s+"""), " ").trim()
        return ParsedQuickInput(
            cleanTitle = cleaned.ifBlank { raw.trim() },
            dueAtMillis = if (hasDate) targetCal.timeInMillis else null,
            hasTime = hasTime,
            priority = priority,
            recurrence = recurrence,
            matchedListId = matchedList?.id,
            matchedListName = matchedList?.name,
            tags = tags.distinct(),
            isFlagged = isFlagged,
            estimatedMinutes = estimatedMinutes
        )
    }

    private fun advanceToWeekday(cal: Calendar, targetDayOfWeek: Int) {
        var added = 0
        do {
            cal.add(Calendar.DAY_OF_YEAR, 1)
            added++
        } while (cal.get(Calendar.DAY_OF_WEEK) != targetDayOfWeek && added <= 7)
    }
}
