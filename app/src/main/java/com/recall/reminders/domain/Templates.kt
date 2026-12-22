package com.recall.reminders.domain

import com.recall.reminders.data.IosColorKey
import com.recall.reminders.data.ListIconKey
import com.recall.reminders.data.Priority
import com.recall.reminders.data.Recurrence

data class ReminderTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val defaultNotes: String,
    val priority: Priority,
    val recurrence: Recurrence,
    val estimatedMinutes: Int,
    val tags: List<String>,
    val subtasks: List<String>,
    val colorKey: IosColorKey,
    val iconKey: ListIconKey,
    val defaultHourOffset: Int = 2,
    val dayOffset: Int = 0
)

object ExecutiveTemplates {
    val all = listOf(
        ReminderTemplate(
            id = "invoice_followup",
            title = "Follow up on pending invoice",
            subtitle = "Keep cashflow healthy with polite check-in",
            defaultNotes = "Confirm invoice receipt, due date, and payment reference number.",
            priority = Priority.HIGH,
            recurrence = Recurrence.NONE,
            estimatedMinutes = 10,
            tags = listOf("invoice", "followup", "cashflow"),
            subtasks = listOf(
                "Verify bank statement for incoming payment",
                "Attach PDF invoice & payment details",
                "Send polite follow-up email"
            ),
            colorKey = IosColorKey.GREEN,
            iconKey = ListIconKey.RECEIPT,
            dayOffset = 0
        ),
        ReminderTemplate(
            id = "proposal_checkin",
            title = "Client proposal check-in",
            subtitle = "Close open deals before they cool down",
            defaultNotes = "Ask if there are questions on scope, timeline, or retainer pricing.",
            priority = Priority.HIGH,
            recurrence = Recurrence.NONE,
            estimatedMinutes = 15,
            tags = listOf("proposal", "sales", "client"),
            subtasks = listOf(
                "Review sent proposal highlights",
                "Draft 2-line check-in with next step",
                "Offer 10-min walkthrough call"
            ),
            colorKey = IosColorKey.INDIGO,
            iconKey = ListIconKey.PEOPLE,
            dayOffset = 1
        ),
        ReminderTemplate(
            id = "weekly_review",
            title = "Weekly CEO / freelancer review",
            subtitle = "Reset priorities, clear inbox, protect focus",
            defaultNotes = "Look back at wins, billable hours, overdue commitments, and next week's Top 3.",
            priority = Priority.MEDIUM,
            recurrence = Recurrence.WEEKLY,
            estimatedMinutes = 30,
            tags = listOf("review", "planning", "focus"),
            subtasks = listOf(
                "Reconcile completed tasks & billable time",
                "Follow up on waiting-for items",
                "Block deep-work hours for next week"
            ),
            colorKey = IosColorKey.BLUE,
            iconKey = ListIconKey.ROCKET,
            dayOffset = 0
        ),
        ReminderTemplate(
            id = "meeting_prep",
            title = "Prepare client meeting agenda",
            subtitle = "Walk in prepared in 15 minutes",
            defaultNotes = "Send crisp 3-bullet agenda ahead of call to save everyone time.",
            priority = Priority.MEDIUM,
            recurrence = Recurrence.NONE,
            estimatedMinutes = 15,
            tags = listOf("meeting", "agenda"),
            subtasks = listOf(
                "List key decisions needed",
                "Gather links or KPI snapshots",
                "Share agenda in invite"
            ),
            colorKey = IosColorKey.ORANGE,
            iconKey = ListIconKey.CALENDAR,
            dayOffset = 0
        ),
        ReminderTemplate(
            id = "tax_compliance",
            title = "Tax & GST filing checkpoint",
            subtitle = "Zero last-minute accountant panic",
            defaultNotes = "Collect invoices, expense receipts, bank statement CSV, and TDS records.",
            priority = Priority.HIGH,
            recurrence = Recurrence.MONTHLY,
            estimatedMinutes = 45,
            tags = listOf("tax", "finance", "compliance"),
            subtasks = listOf(
                "Export monthly sales invoices",
                "Download SaaS & travel receipts",
                "Share folder link with accountant"
            ),
            colorKey = IosColorKey.RED,
            iconKey = ListIconKey.SHIELD,
            dayOffset = 1
        ),
        ReminderTemplate(
            id = "contract_renewal",
            title = "Retainer / contract renewal check",
            subtitle = "Review terms 30 days before expiry",
            defaultNotes = "Evaluate scope creep, updated pricing, and key deliverables for renewal.",
            priority = Priority.MEDIUM,
            recurrence = Recurrence.NONE,
            estimatedMinutes = 30,
            tags = listOf("contract", "vip", "retainer"),
            subtasks = listOf(
                "Document delivered impact & ROI",
                "Prepare renewal proposal options",
                "Schedule renewal conversation"
            ),
            colorKey = IosColorKey.PURPLE,
            iconKey = ListIconKey.DOCUMENT,
            dayOffset = 3
        )
    )
}
