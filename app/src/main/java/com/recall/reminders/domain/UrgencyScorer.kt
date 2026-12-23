package com.recall.reminders.domain

import com.recall.reminders.data.Priority
import com.recall.reminders.data.ReminderEntity

data class UrgencyAssessment(
    val score: Int,          // 0..100
    val label: String        // "Critical", "High Impact", "Due Soon", "Standard"
)

/**
 * Deterministic, offline-first urgency scoring for busy founders & freelancers.
 * Combines overdue penalty, priority weight, flag status, client presence, and due proximity.
 */
object UrgencyScorer {

    fun assess(
        reminder: ReminderEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): UrgencyAssessment {
        if (reminder.isCompleted) {
            return UrgencyAssessment(score = 0, label = "Done")
        }

        var score = 10

        // Priority weight (0..35)
        score += when (reminder.priority) {
            Priority.URGENT -> 35
            Priority.HIGH -> 25
            Priority.MEDIUM -> 14
            Priority.LOW -> 5
            Priority.NONE -> 0
        }

        // Flagged boost (+12)
        if (reminder.isFlagged) score += 12

        // Client / contact context boost (+8)
        if (reminder.clientName.isNotBlank() || reminder.phone.isNotBlank() || reminder.email.isNotBlank()) {
            score += 8
        }

        // Due date proximity & overdue penalty (0..35)
        val due = reminder.effectiveDueMillis
        if (due != null) {
            val deltaHours = (due - nowMillis) / (1000.0 * 60.0 * 60.0)
            score += when {
                deltaHours < -24 -> 35   // Overdue > 1 day
                deltaHours < 0 -> 28     // Overdue today
                deltaHours <= 3 -> 22    // Due within 3 hours
                deltaHours <= 12 -> 15   // Due later today
                deltaHours <= 36 -> 8    // Due tomorrow
                else -> 2
            }
        }

        val clamped = score.coerceIn(0, 100)
        val label = when {
            clamped >= 75 -> "Critical"
            clamped >= 50 -> "High Impact"
            clamped >= 30 -> "Due Soon"
            else -> "Standard"
        }
        return UrgencyAssessment(score = clamped, label = label)
    }
}
