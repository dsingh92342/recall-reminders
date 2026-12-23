package com.recall.reminders.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class Priority(val level: Int, val label: String, val badge: String) {
    NONE(0, "None", ""),
    LOW(1, "Low", "!"),
    MEDIUM(2, "Medium", "!!"),
    HIGH(3, "High", "!!!"),
    URGENT(4, "Urgent", "URGENT")
}

enum class TaskStatus(val label: String) {
    BACKLOG("Backlog"),
    TODO("Todo"),
    IN_PROGRESS("In Progress"),
    DONE("Done")
}

enum class InvoiceStatus(val label: String) {
    NONE("No Invoice"),
    DRAFT("Draft"),
    SENT("Sent"),
    OVERDUE("Overdue"),
    PAID("Paid")
}

enum class Recurrence(val label: String, val shortLabel: String) {
    NONE("Never", ""),
    HOURLY("Hourly", "Hourly"),
    DAILY("Daily", "Daily"),
    WEEKDAYS("Weekdays", "Mon–Fri"),
    WEEKLY("Weekly", "Weekly"),
    BIWEEKLY("Every 2 Weeks", "Biweekly"),
    MONTHLY("Monthly", "Monthly"),
    YEARLY("Yearly", "Yearly")
}

enum class EarlyAlert(val minutes: Int, val label: String) {
    NONE(-1, "No early alert"),
    AT_TIME(0, "At time of event"),
    TEN_MIN(10, "10 min before"),
    THIRTY_MIN(30, "30 min before"),
    ONE_HOUR(60, "1 hour before"),
    ONE_DAY(1440, "1 day before");

    companion object {
        fun fromMinutes(minutes: Int): EarlyAlert =
            entries.find { it.minutes == minutes } ?: AT_TIME
    }
}

enum class SmartListType(val title: String) {
    TODAY("Today"),
    SCHEDULED("Scheduled"),
    ALL("All"),
    FLAGGED("Flagged"),
    URGENT("Urgent"),
    COMPLETED("Completed")
}

enum class SortOrder(val label: String) {
    SMART("Smart Priority"),
    DUE_DATE("Due Date"),
    PRIORITY("Priority"),
    TITLE("Title (A–Z)"),
    CREATED("Newest First")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class IosColorKey(val hexLight: Long, val hexDark: Long, val label: String) {
    BLUE(0xFF007AFF, 0xFF0A84FF, "Blue"),
    RED(0xFFFF3B30, 0xFFFF453A, "Red"),
    ORANGE(0xFFFF9500, 0xFFFF9F0A, "Orange"),
    YELLOW(0xFFFFCC00, 0xFFFFD60A, "Yellow"),
    GREEN(0xFF34C759, 0xFF30D158, "Green"),
    TEAL(0xFF30B0C7, 0xFF40CBE0, "Teal"),
    INDIGO(0xFF5856D6, 0xFF5E5CE6, "Indigo"),
    PURPLE(0xFFAF52DE, 0xFFBF5AF2, "Purple"),
    PINK(0xFFFF2D55, 0xFFFF375F, "Pink"),
    SLATE(0xFF636366, 0xFF98989D, "Slate");

    companion object {
        fun fromKey(key: String): IosColorKey =
            entries.find { it.name.equals(key, ignoreCase = true) } ?: BLUE
    }
}

enum class ListIconKey(val label: String) {
    LIST("List"),
    INBOX("Inbox"),
    BRIEFCASE("Work"),
    PEOPLE("Clients"),
    RECEIPT("Finance"),
    CALENDAR("Meetings"),
    LIGHTBULB("Ideas"),
    ROCKET("Launch"),
    FLAG("Priority"),
    HOME("Personal"),
    STAR("VIP"),
    PHONE("Calls"),
    DOCUMENT("Docs"),
    SHIELD("Legal"),
    CART("Errands"),
    HEART("Health");

    companion object {
        fun fromKey(key: String): ListIconKey =
            entries.find { it.name.equals(key, ignoreCase = true) } ?: LIST
    }
}

@Entity(tableName = "reminder_lists")
data class ReminderListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorKey: String = IosColorKey.BLUE.name,
    val iconKey: String = ListIconKey.LIST.name,
    val isPinned: Boolean = false,
    val sortOrder: Int = 0,
    val isDefault: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = ReminderListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("listId"),
        Index("dueAtMillis"),
        Index("isCompleted"),
        Index("isFlagged")
    ]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val title: String,
    val notes: String = "",
    val dueAtMillis: Long? = null,
    val hasTime: Boolean = false,
    val priority: Priority = Priority.NONE,
    val isFlagged: Boolean = false,
    val isCompleted: Boolean = false,
    val completedAtMillis: Long? = null,
    val recurrence: Recurrence = Recurrence.NONE,
    val earlyAlertMinutes: Int = 0,
    val tagsCsv: String = "",
    val clientName: String = "",
    val phone: String = "",
    val email: String = "",
    val url: String = "",
    val location: String = "",
    val estimatedMinutes: Int = 0,
    val snoozedUntilMillis: Long? = null,
    val invoiceAmount: Double = 0.0,
    val invoiceCurrency: String = "USD",
    val invoiceStatus: InvoiceStatus = InvoiceStatus.NONE,
    val meetingAgenda: String = "",
    val taskStatus: TaskStatus = TaskStatus.TODO,
    val sortOrder: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val tags: List<String>
        get() = tagsCsv.split(",")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotEmpty() }

    val effectiveDueMillis: Long?
        get() = snoozedUntilMillis ?: dueAtMillis
}

@Entity(
    tableName = "subtasks",
    foreignKeys = [
        ForeignKey(
            entity = ReminderEntity::class,
            parentColumns = ["id"],
            childColumns = ["reminderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("reminderId")]
)
data class SubtaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reminderId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val sortOrder: Int = 0
)

data class ReminderWithSubtasks(
    @Embedded val reminder: ReminderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "reminderId"
    )
    val subtasks: List<SubtaskEntity> = emptyList()
) {
    val sortedSubtasks: List<SubtaskEntity>
        get() = subtasks.sortedWith(compareBy<SubtaskEntity> { it.isCompleted }.thenBy { it.sortOrder }.thenBy { it.id })

    val completedSubtaskCount: Int
        get() = subtasks.count { it.isCompleted }
}

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val company: String = "",
    val role: String = "",
    val phone: String = "",
    val email: String = "",
    val website: String = "",
    val notes: String = "",
    val retainerAmount: Double = 0.0,
    val currency: String = "USD",
    val isVip: Boolean = false,
    val lastContactMillis: Long = System.currentTimeMillis(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val defaultListId: Long = 1L,
    val defaultAlertHour: Int = 9,
    val defaultAlertMinute: Int = 0,
    val morningBriefEnabled: Boolean = true,
    val morningBriefHour: Int = 8,
    val morningBriefMinute: Int = 30,
    val workStartHour: Int = 9,
    val workEndHour: Int = 18,
    val hapticsEnabled: Boolean = true,
    val confirmDelete: Boolean = true,
    val showCompletedByDefault: Boolean = false,
    val defaultSortOrder: SortOrder = SortOrder.SMART,
    val showMorningBriefCard: Boolean = true,
    val quickCaptureSound: Boolean = true,
    val userName: String = "Executive"
)
