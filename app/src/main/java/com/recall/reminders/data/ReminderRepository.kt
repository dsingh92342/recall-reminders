package com.recall.reminders.data

import com.recall.reminders.notifications.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class ReminderRepository(
    private val db: RecallDatabase,
    private val scheduler: ReminderScheduler
) {
    private val listDao = db.listDao()
    private val reminderDao = db.reminderDao()
    private val subtaskDao = db.subtaskDao()
    private val clientDao = db.clientDao()

    fun observeLists(): Flow<List<ReminderListEntity>> = listDao.observeAllLists()
    fun observeAllReminders(): Flow<List<ReminderWithSubtasks>> = reminderDao.observeAllWithSubtasks()
    fun observeClients(): Flow<List<ClientEntity>> = clientDao.observeAllClients()

    suspend fun saveClient(client: ClientEntity): Long {
        return if (client.id == 0L) clientDao.insert(client) else {
            clientDao.update(client)
            client.id
        }
    }

    suspend fun deleteClient(client: ClientEntity) {
        clientDao.delete(client)
    }

    suspend fun cycleInvoiceStatus(reminderId: Long) {
        val existing = reminderDao.getById(reminderId) ?: return
        val next = when (existing.invoiceStatus) {
            InvoiceStatus.NONE -> InvoiceStatus.DRAFT
            InvoiceStatus.DRAFT -> InvoiceStatus.SENT
            InvoiceStatus.SENT -> InvoiceStatus.PAID
            InvoiceStatus.OVERDUE -> InvoiceStatus.PAID
            InvoiceStatus.PAID -> InvoiceStatus.SENT
        }
        reminderDao.update(existing.copy(invoiceStatus = next, updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun rescheduleOverdueToToday(defaultHour: Int, defaultMinute: Int): Int {
        val all = reminderDao.getAllWithSubtasks()
        val now = System.currentTimeMillis()
        val targetCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, defaultHour)
            set(Calendar.MINUTE, defaultMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now) add(Calendar.HOUR_OF_DAY, 2)
        }
        var count = 0
        all.forEach { item ->
            val r = item.reminder
            val due = r.effectiveDueMillis
            if (!r.isCompleted && due != null && due < now) {
                val updated = r.copy(
                    dueAtMillis = targetCal.timeInMillis,
                    hasTime = true,
                    snoozedUntilMillis = null,
                    updatedAtMillis = now
                )
                reminderDao.update(updated)
                scheduler.scheduleReminder(updated)
                count++
            }
        }
        return count
    }

    suspend fun getAllLists(): List<ReminderListEntity> = listDao.getAllLists()
    suspend fun getDefaultListId(): Long = listDao.getDefaultList()?.id ?: listDao.getAllLists().firstOrNull()?.id ?: 1L
    suspend fun getReminderWithSubtasks(id: Long): ReminderWithSubtasks? = reminderDao.getByIdWithSubtasks(id)

    suspend fun saveList(list: ReminderListEntity): Long {
        return if (list.id == 0L) {
            val nextOrder = listDao.getAllLists().size
            listDao.insert(list.copy(sortOrder = nextOrder))
        } else {
            listDao.update(list)
            list.id
        }
    }

    suspend fun deleteList(list: ReminderListEntity) {
        if (list.isDefault) return
        // Cancel scheduled alarms for reminders inside this list
        val reminders = reminderDao.getAllWithSubtasks().filter { it.reminder.listId == list.id }
        reminders.forEach { scheduler.cancelReminder(it.reminder.id) }
        listDao.delete(list)
    }

    suspend fun toggleListPin(list: ReminderListEntity) {
        listDao.update(list.copy(isPinned = !list.isPinned))
    }

    suspend fun saveReminder(reminder: ReminderEntity, subtasks: List<SubtaskEntity>? = null): Long {
        val now = System.currentTimeMillis()
        val toSave = reminder.copy(updatedAtMillis = now)
        val id = if (toSave.id == 0L) {
            reminderDao.insert(toSave)
        } else {
            reminderDao.update(toSave)
            toSave.id
        }

        if (subtasks != null) {
            subtaskDao.deleteAllForReminder(id)
            val cleaned = subtasks
                .filter { it.title.isNotBlank() }
                .mapIndexed { idx, s -> s.copy(id = 0, reminderId = id, sortOrder = idx) }
            if (cleaned.isNotEmpty()) {
                subtaskDao.insertAll(cleaned)
            }
        }

        val saved = toSave.copy(id = id)
        if (!saved.isCompleted && saved.effectiveDueMillis != null) {
            scheduler.scheduleReminder(saved)
        } else {
            scheduler.cancelReminder(id)
        }
        return id
    }

    suspend fun toggleComplete(reminderId: Long): CompleteOutcome {
        val existing = reminderDao.getById(reminderId) ?: return CompleteOutcome.None
        val now = System.currentTimeMillis()
        val markingDone = !existing.isCompleted

        if (markingDone) {
            val updated = existing.copy(
                isCompleted = true,
                completedAtMillis = now,
                snoozedUntilMillis = null,
                updatedAtMillis = now
            )
            reminderDao.update(updated)
            scheduler.cancelReminder(existing.id)

            // If recurring, automatically spawn the next occurrence!
            var spawnedId: Long? = null
            if (existing.recurrence != Recurrence.NONE) {
                val baseMillis = existing.dueAtMillis ?: now
                val nextMillis = computeNextOccurrence(baseMillis, existing.recurrence)
                val nextReminder = existing.copy(
                    id = 0,
                    isCompleted = false,
                    completedAtMillis = null,
                    dueAtMillis = nextMillis,
                    snoozedUntilMillis = null,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                spawnedId = reminderDao.insert(nextReminder)
                // Copy subtasks unchecked for the next cycle
                val oldSubtasks = subtaskDao.getForReminder(existing.id)
                if (oldSubtasks.isNotEmpty()) {
                    subtaskDao.insertAll(
                        oldSubtasks.map {
                            it.copy(id = 0, reminderId = spawnedId, isCompleted = false)
                        }
                    )
                }
                scheduler.scheduleReminder(nextReminder.copy(id = spawnedId))
            }
            return CompleteOutcome.Completed(existing, spawnedId)
        } else {
            val updated = existing.copy(
                isCompleted = false,
                completedAtMillis = null,
                updatedAtMillis = now
            )
            reminderDao.update(updated)
            if (updated.effectiveDueMillis != null) {
                scheduler.scheduleReminder(updated)
            }
            return CompleteOutcome.Uncompleted(updated)
        }
    }

    suspend fun undoComplete(previous: ReminderEntity, spawnedRecurringId: Long?) {
        reminderDao.update(previous)
        if (previous.effectiveDueMillis != null && !previous.isCompleted) {
            scheduler.scheduleReminder(previous)
        }
        if (spawnedRecurringId != null) {
            scheduler.cancelReminder(spawnedRecurringId)
            reminderDao.deleteById(spawnedRecurringId)
        }
    }

    suspend fun toggleFlag(reminderId: Long) {
        val existing = reminderDao.getById(reminderId) ?: return
        reminderDao.update(existing.copy(isFlagged = !existing.isFlagged, updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun toggleSubtask(subtask: SubtaskEntity) {
        subtaskDao.update(subtask.copy(isCompleted = !subtask.isCompleted))
    }

    suspend fun addSubtask(reminderId: Long, title: String) {
        if (title.isBlank()) return
        val existing = subtaskDao.getForReminder(reminderId)
        subtaskDao.insert(
            SubtaskEntity(
                reminderId = reminderId,
                title = title.trim(),
                sortOrder = existing.size
            )
        )
    }

    suspend fun snoozeReminder(reminderId: Long, untilMillis: Long) {
        val existing = reminderDao.getById(reminderId) ?: return
        val updated = existing.copy(
            dueAtMillis = untilMillis,
            hasTime = true,
            snoozedUntilMillis = null,
            isCompleted = false,
            updatedAtMillis = System.currentTimeMillis()
        )
        reminderDao.update(updated)
        scheduler.scheduleReminder(updated)
    }

    suspend fun deleteReminder(reminderId: Long) {
        scheduler.cancelReminder(reminderId)
        reminderDao.deleteById(reminderId)
    }

    suspend fun restoreReminder(item: ReminderWithSubtasks) {
        val id = reminderDao.insert(item.reminder)
        if (item.subtasks.isNotEmpty()) {
            subtaskDao.insertAll(item.subtasks.map { it.copy(id = 0, reminderId = id) })
        }
        if (!item.reminder.isCompleted && item.reminder.effectiveDueMillis != null) {
            scheduler.scheduleReminder(item.reminder.copy(id = id))
        }
    }

    suspend fun clearCompleted() {
        reminderDao.deleteAllCompleted()
    }

    suspend fun rescheduleAllPending() {
        val pending = reminderDao.getPendingScheduled()
        pending.forEach { scheduler.scheduleReminder(it) }
    }

    suspend fun loadSampleData() {
        RecallDatabase.seedIfEmpty(db, forceSamples = true)
        rescheduleAllPending()
    }

    suspend fun exportBackupJson(): String {
        val lists = listDao.getAllLists()
        val items = reminderDao.getAllWithSubtasks()
        val root = JSONObject().apply {
            put("app", "Recall")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("lists", JSONArray().apply {
                lists.forEach { list ->
                    put(JSONObject().apply {
                        put("id", list.id)
                        put("name", list.name)
                        put("colorKey", list.colorKey)
                        put("iconKey", list.iconKey)
                        put("isPinned", list.isPinned)
                    })
                }
            })
            put("reminders", JSONArray().apply {
                items.forEach { item ->
                    val r = item.reminder
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("listId", r.listId)
                        put("title", r.title)
                        put("notes", r.notes)
                        put("dueAtMillis", r.dueAtMillis ?: JSONObject.NULL)
                        put("hasTime", r.hasTime)
                        put("priority", r.priority.name)
                        put("isFlagged", r.isFlagged)
                        put("isCompleted", r.isCompleted)
                        put("recurrence", r.recurrence.name)
                        put("clientName", r.clientName)
                        put("tags", r.tagsCsv)
                        put("estimatedMinutes", r.estimatedMinutes)
                        put("subtasks", JSONArray().apply {
                            item.subtasks.forEach { s ->
                                put(JSONObject().apply {
                                    put("title", s.title)
                                    put("isCompleted", s.isCompleted)
                                })
                            }
                        })
                    })
                }
            })
        }
        return root.toString(2)
    }

    companion object {
        fun computeNextOccurrence(currentMillis: Long, recurrence: Recurrence): Long {
            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply { timeInMillis = maxOf(currentMillis, now - 60_000L) }
            // Preserve original hour/minute
            val orig = Calendar.getInstance().apply { timeInMillis = currentMillis }
            cal.set(Calendar.HOUR_OF_DAY, orig.get(Calendar.HOUR_OF_DAY))
            cal.set(Calendar.MINUTE, orig.get(Calendar.MINUTE))
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)

            do {
                when (recurrence) {
                    Recurrence.NONE -> return currentMillis
                    Recurrence.HOURLY -> cal.add(Calendar.HOUR_OF_DAY, 1)
                    Recurrence.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                    Recurrence.WEEKDAYS -> {
                        do {
                            cal.add(Calendar.DAY_OF_YEAR, 1)
                        } while (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY ||
                            cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
                        )
                    }
                    Recurrence.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
                    Recurrence.BIWEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 2)
                    Recurrence.MONTHLY -> cal.add(Calendar.MONTH, 1)
                    Recurrence.YEARLY -> cal.add(Calendar.YEAR, 1)
                }
            } while (cal.timeInMillis <= now)

            return cal.timeInMillis
        }
    }
}

sealed interface CompleteOutcome {
    data object None : CompleteOutcome
    data class Completed(val previous: ReminderEntity, val spawnedRecurringId: Long?) : CompleteOutcome
    data class Uncompleted(val updated: ReminderEntity) : CompleteOutcome
}
