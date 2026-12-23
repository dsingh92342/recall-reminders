package com.recall.reminders.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.Calendar

class RecallConverters {
    @TypeConverter
    fun fromPriority(value: Priority): String = value.name

    @TypeConverter
    fun toPriority(value: String): Priority =
        runCatching { Priority.valueOf(value) }.getOrDefault(Priority.NONE)

    @TypeConverter
    fun fromRecurrence(value: Recurrence): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): Recurrence =
        runCatching { Recurrence.valueOf(value) }.getOrDefault(Recurrence.NONE)

    @TypeConverter
    fun fromInvoiceStatus(value: InvoiceStatus): String = value.name

    @TypeConverter
    fun toInvoiceStatus(value: String): InvoiceStatus =
        runCatching { InvoiceStatus.valueOf(value) }.getOrDefault(InvoiceStatus.NONE)

    @TypeConverter
    fun fromTaskStatus(value: TaskStatus): String = value.name

    @TypeConverter
    fun toTaskStatus(value: String): TaskStatus =
        runCatching { TaskStatus.valueOf(value) }.getOrDefault(TaskStatus.TODO)
}

@Database(
    entities = [
        ReminderListEntity::class,
        ReminderEntity::class,
        SubtaskEntity::class,
        ClientEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(RecallConverters::class)
abstract class RecallDatabase : RoomDatabase() {
    abstract fun listDao(): ReminderListDao
    abstract fun reminderDao(): ReminderDao
    abstract fun subtaskDao(): SubtaskDao
    abstract fun clientDao(): ClientDao

    companion object {
        @Volatile
        private var INSTANCE: RecallDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN invoiceAmount REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE reminders ADD COLUMN invoiceCurrency TEXT NOT NULL DEFAULT 'USD'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN invoiceStatus TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE reminders ADD COLUMN meetingAgenda TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS clients (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        company TEXT NOT NULL,
                        role TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        email TEXT NOT NULL,
                        website TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        retainerAmount REAL NOT NULL,
                        currency TEXT NOT NULL,
                        isVip INTEGER NOT NULL,
                        lastContactMillis INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE reminders ADD COLUMN taskStatus TEXT NOT NULL DEFAULT 'TODO'")
            }
        }

        fun getInstance(context: Context): RecallDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RecallDatabase::class.java,
                    "recall_reminders.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }

        suspend fun seedIfEmpty(db: RecallDatabase, forceSamples: Boolean = false) {
            val listDao = db.listDao()
            val reminderDao = db.reminderDao()
            val subtaskDao = db.subtaskDao()
            val clientDao = db.clientDao()

            if (clientDao.count() == 0) {
                clientDao.insertAll(
                    listOf(
                        ClientEntity(
                            name = "Aarav Mehta",
                            company = "Meridian Labs",
                            role = "Founder & CEO",
                            phone = "+919811045678",
                            email = "aarav@meridianlabs.io",
                            website = "https://meridianlabs.io",
                            notes = "Prefers concise Loom updates + Tuesday check-ins.",
                            retainerAmount = 4500.0,
                            currency = "USD",
                            isVip = true
                        ),
                        ClientEntity(
                            name = "Priya Nair",
                            company = "Verve Digital",
                            role = "VP Product",
                            phone = "+919820012345",
                            email = "priya@vervedigital.in",
                            website = "https://vervedigital.in",
                            notes = "Brand handoff & Q2 roadmap partner.",
                            retainerAmount = 2800.0,
                            currency = "USD",
                            isVip = true
                        ),
                        ClientEntity(
                            name = "Northstar Accounts",
                            company = "Northstar Studio",
                            role = "Finance Lead",
                            email = "accounts@northstar.co",
                            notes = "Net-15 invoice terms; send PDF + bank link.",
                            retainerAmount = 1950.0,
                            currency = "USD",
                            isVip = false
                        )
                    )
                )
            }

            val existingLists = listDao.getAllLists()
            val listIds = if (existingLists.isEmpty()) {
                val defaultLists = listOf(
                    ReminderListEntity(
                        name = "Inbox",
                        colorKey = IosColorKey.BLUE.name,
                        iconKey = ListIconKey.INBOX.name,
                        isPinned = false,
                        sortOrder = 0,
                        isDefault = true
                    ),
                    ReminderListEntity(
                        name = "Clients",
                        colorKey = IosColorKey.INDIGO.name,
                        iconKey = ListIconKey.PEOPLE.name,
                        isPinned = true,
                        sortOrder = 1
                    ),
                    ReminderListEntity(
                        name = "Invoices & Finance",
                        colorKey = IosColorKey.GREEN.name,
                        iconKey = ListIconKey.RECEIPT.name,
                        isPinned = true,
                        sortOrder = 2
                    ),
                    ReminderListEntity(
                        name = "Meetings",
                        colorKey = IosColorKey.ORANGE.name,
                        iconKey = ListIconKey.CALENDAR.name,
                        isPinned = false,
                        sortOrder = 3
                    ),
                    ReminderListEntity(
                        name = "Personal",
                        colorKey = IosColorKey.PURPLE.name,
                        iconKey = ListIconKey.HOME.name,
                        isPinned = false,
                        sortOrder = 4
                    )
                )
                listDao.insertAll(defaultLists)
            } else {
                existingLists.map { it.id }
            }

            if (reminderDao.count() > 0 && !forceSamples) return

            val inboxId = listIds.getOrElse(0) { 1L }
            val clientsId = listIds.getOrElse(1) { inboxId }
            val financeId = listIds.getOrElse(2) { inboxId }
            val meetingsId = listIds.getOrElse(3) { inboxId }
            val personalId = listIds.getOrElse(4) { inboxId }

            fun at(dayOffset: Int, hour: Int, minute: Int): Long {
                return Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, dayOffset)
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            }

            // Overdue executive item
            val r1 = reminderDao.insert(
                ReminderEntity(
                    listId = financeId,
                    title = "Follow up on Invoice #INV-2048",
                    notes = "Net-15 passed yesterday. Send polite payment reminder PDF and updated bank link.",
                    dueAtMillis = at(-1, 16, 0),
                    hasTime = true,
                    priority = Priority.URGENT,
                    isFlagged = true,
                    earlyAlertMinutes = 30,
                    tagsCsv = "invoice,followup,cashflow",
                    clientName = "Northstar Studio",
                    email = "accounts@northstar.co",
                    estimatedMinutes = 10,
                    invoiceAmount = 1950.0,
                    invoiceCurrency = "USD",
                    invoiceStatus = InvoiceStatus.OVERDUE
                )
            )
            subtaskDao.insertAll(
                listOf(
                    SubtaskEntity(reminderId = r1, title = "Verify bank feed for wire transfer", sortOrder = 0),
                    SubtaskEntity(reminderId = r1, title = "Attach revised invoice PDF", sortOrder = 1)
                )
            )

            // Today items
            val r2 = reminderDao.insert(
                ReminderEntity(
                    listId = clientsId,
                    title = "Send Q1 product redesign proposal",
                    notes = "Include 3-tier retainer options (Starter, Growth, Dedicated Partner) and delivery timeline.",
                    dueAtMillis = at(0, 14, 0),
                    hasTime = true,
                    priority = Priority.HIGH,
                    isFlagged = true,
                    earlyAlertMinutes = 30,
                    tagsCsv = "proposal,retainer",
                    clientName = "Aarav Mehta · Meridian Labs",
                    email = "aarav@meridianlabs.io",
                    url = "https://docs.google.com",
                    estimatedMinutes = 45
                )
            )
            subtaskDao.insertAll(
                listOf(
                    SubtaskEntity(reminderId = r2, title = "Finalize scope boundaries", isCompleted = true, sortOrder = 0),
                    SubtaskEntity(reminderId = r2, title = "Double-check milestone pricing", sortOrder = 1),
                    SubtaskEntity(reminderId = r2, title = "Export executive summary slide", sortOrder = 2)
                )
            )

            reminderDao.insert(
                ReminderEntity(
                    listId = meetingsId,
                    title = "Weekly sprint sync with engineering",
                    notes = "Review API blockers, checkout latency numbers, and Friday release readiness.",
                    dueAtMillis = at(0, 16, 30),
                    hasTime = true,
                    priority = Priority.MEDIUM,
                    recurrence = Recurrence.WEEKLY,
                    earlyAlertMinutes = 10,
                    tagsCsv = "sync,product",
                    clientName = "Internal Team",
                    url = "https://meet.google.com",
                    location = "Zoom / Boardroom",
                    estimatedMinutes = 30
                )
            )

            reminderDao.insert(
                ReminderEntity(
                    listId = clientsId,
                    title = "Quick check-in call with Priya Nair",
                    notes = "Confirm sign-off on brand guidelines before dev handoff.",
                    dueAtMillis = at(0, 18, 0),
                    hasTime = true,
                    priority = Priority.MEDIUM,
                    tagsCsv = "call,handoff",
                    clientName = "Priya Nair · Verve Digital",
                    phone = "+919820012345",
                    estimatedMinutes = 15
                )
            )

            // Upcoming items
            reminderDao.insert(
                ReminderEntity(
                    listId = financeId,
                    title = "Monthly GST & expense reconciliation",
                    notes = "Export SaaS receipts, contractor payouts, and travel logs for CA.",
                    dueAtMillis = at(1, 10, 0),
                    hasTime = true,
                    priority = Priority.HIGH,
                    recurrence = Recurrence.MONTHLY,
                    earlyAlertMinutes = 60,
                    tagsCsv = "tax,finance,monthly",
                    clientName = "R. Kapoor & Associates",
                    email = "ca@kapoorassociates.in",
                    estimatedMinutes = 60
                )
            )

            val r6 = reminderDao.insert(
                ReminderEntity(
                    listId = clientsId,
                    title = "Renew annual retainer agreement",
                    notes = "Propose 10% scope adjustment and quarterly strategy workshop.",
                    dueAtMillis = at(3, 11, 0),
                    hasTime = true,
                    priority = Priority.HIGH,
                    isFlagged = true,
                    earlyAlertMinutes = 1440,
                    tagsCsv = "contract,retainer,vip",
                    clientName = "Cobalt Health",
                    email = "ops@cobalthealth.com",
                    estimatedMinutes = 30
                )
            )
            subtaskDao.insertAll(
                listOf(
                    SubtaskEntity(reminderId = r6, title = "Summarize 2026 ROI wins", sortOrder = 0),
                    SubtaskEntity(reminderId = r6, title = "Draft updated SLA clause", sortOrder = 1)
                )
            )

            reminderDao.insert(
                ReminderEntity(
                    listId = inboxId,
                    title = "Plan Friday deep-work priorities",
                    notes = "Clear inbox zero and block 3 focused hours for client delivery.",
                    dueAtMillis = at(2, 9, 0),
                    hasTime = true,
                    priority = Priority.LOW,
                    recurrence = Recurrence.WEEKDAYS,
                    tagsCsv = "planning,focus",
                    estimatedMinutes = 15
                )
            )

            reminderDao.insert(
                ReminderEntity(
                    listId = personalId,
                    title = "Book flight & hotel for Mumbai summit",
                    notes = "Prefer morning flight, stay near BKC venue.",
                    dueAtMillis = at(4, 19, 0),
                    hasTime = false,
                    priority = Priority.LOW,
                    tagsCsv = "travel",
                    estimatedMinutes = 20
                )
            )

            // One completed task so Completed smart list isn't blank
            reminderDao.insert(
                ReminderEntity(
                    listId = financeId,
                    title = "Pay contractor invoice — UI icons",
                    notes = "Cleared via instant transfer. Receipt archived in Drive.",
                    dueAtMillis = at(0, 9, 30),
                    hasTime = true,
                    priority = Priority.MEDIUM,
                    isCompleted = true,
                    completedAtMillis = System.currentTimeMillis() - 3600_000L,
                    tagsCsv = "paid,contractor",
                    estimatedMinutes = 10
                )
            )
        }
    }
}
