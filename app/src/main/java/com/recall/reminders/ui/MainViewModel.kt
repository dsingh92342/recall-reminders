package com.recall.reminders.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.recall.reminders.RecallApp
import com.recall.reminders.data.ClientEntity
import com.recall.reminders.data.CompleteOutcome
import com.recall.reminders.data.Priority
import com.recall.reminders.data.ReminderEntity
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.SmartListType
import com.recall.reminders.data.SortOrder
import com.recall.reminders.data.SubtaskEntity
import com.recall.reminders.data.UserSettings
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.domain.ParsedQuickInput
import com.recall.reminders.domain.ReminderTemplate
import com.recall.reminders.ui.screens.HomeStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ToastAction {
    val message: String

    data class UndoComplete(
        override val message: String,
        val previous: ReminderEntity,
        val spawnedRecurringId: Long?
    ) : ToastAction

    data class UndoDelete(
        override val message: String,
        val deleted: ReminderWithSubtasks
    ) : ToastAction

    data class Info(override val message: String) : ToastAction
}

data class MainUiState(
    val lists: List<ReminderListEntity> = emptyList(),
    val reminders: List<ReminderWithSubtasks> = emptyList(),
    val clients: List<ClientEntity> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val stats: HomeStats = HomeStats(0, 0, 0, 0, 0, 0, 0, 0, emptyMap(), emptyList())
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as RecallApp
    private val repository = app.repository
    private val settingsStore = app.settingsStore
    private val scheduler = app.scheduler

    val uiState: StateFlow<MainUiState> = combine(
        repository.observeLists(),
        repository.observeAllReminders(),
        repository.observeClients(),
        settingsStore.settings
    ) { lists, reminders, clients, settings ->
        MainUiState(
            lists = lists,
            reminders = reminders,
            clients = clients,
            settings = settings,
            stats = computeStats(lists, reminders)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private val _toastEvent = MutableStateFlow<ToastAction?>(null)
    val toastEvent: StateFlow<ToastAction?> = _toastEvent.asStateFlow()

    private val _shareJsonEvent = MutableSharedFlow<String>()
    val shareJsonEvent = _shareJsonEvent.asSharedFlow()

    private fun computeStats(
        lists: List<ReminderListEntity>,
        all: List<ReminderWithSubtasks>
    ): HomeStats {
        val open = all.filter { !it.reminder.isCompleted }
        val completed = all.filter { it.reminder.isCompleted }
        val overdue = open.filter { DateFormatters.isOverdue(it.reminder.effectiveDueMillis, it.reminder.hasTime, false) }
        val today = open.filter {
            val d = it.reminder.effectiveDueMillis
            d != null && (DateFormatters.isToday(d) || DateFormatters.isOverdue(d, it.reminder.hasTime, false))
        }
        val scheduled = open.filter { it.reminder.effectiveDueMillis != null }
        val flagged = open.filter { it.reminder.isFlagged }
        val urgent = open.filter { it.reminder.priority == Priority.URGENT || it.reminder.priority == Priority.HIGH }
        val todayFocusMinutes = today.sumOf { it.reminder.estimatedMinutes }

        val listCounts = lists.associate { list ->
            list.id to open.count { it.reminder.listId == list.id }
        }
        val tagMap = mutableMapOf<String, Int>()
        open.forEach { item ->
            item.reminder.tags.forEach { tag ->
                tagMap[tag] = (tagMap[tag] ?: 0) + 1
            }
        }
        val sortedTags = tagMap.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        return HomeStats(
            todayCount = today.size,
            scheduledCount = scheduled.size,
            allCount = open.size,
            flaggedCount = flagged.size,
            urgentCount = urgent.size,
            completedCount = completed.size,
            overdueCount = overdue.size,
            todayFocusMinutes = todayFocusMinutes,
            listCounts = listCounts,
            tags = sortedTags
        )
    }

    fun filterForSmartList(type: SmartListType, all: List<ReminderWithSubtasks>, sortOrder: SortOrder): List<ReminderWithSubtasks> {
        val filtered = when (type) {
            SmartListType.TODAY -> all.filter {
                val r = it.reminder
                val d = r.effectiveDueMillis
                d != null && (DateFormatters.isToday(d) || DateFormatters.isOverdue(d, r.hasTime, false))
            }
            SmartListType.SCHEDULED -> all.filter { it.reminder.effectiveDueMillis != null }
            SmartListType.ALL -> all
            SmartListType.FLAGGED -> all.filter { it.reminder.isFlagged }
            SmartListType.URGENT -> all.filter { it.reminder.priority == Priority.URGENT || it.reminder.priority == Priority.HIGH }
            SmartListType.COMPLETED -> all.filter { it.reminder.isCompleted }
        }
        return sortReminders(filtered, sortOrder)
    }

    fun filterForList(listId: Long, all: List<ReminderWithSubtasks>, sortOrder: SortOrder): List<ReminderWithSubtasks> {
        return sortReminders(all.filter { it.reminder.listId == listId }, sortOrder)
    }

    fun sortReminders(items: List<ReminderWithSubtasks>, order: SortOrder): List<ReminderWithSubtasks> {
        val comparator = when (order) {
            SortOrder.SMART -> compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenByDescending { DateFormatters.isOverdue(it.reminder.effectiveDueMillis, it.reminder.hasTime, it.reminder.isCompleted) }
                .thenByDescending { it.reminder.priority.level }
                .thenBy { it.reminder.effectiveDueMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.reminder.isFlagged }
            SortOrder.DUE_DATE -> compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenBy { it.reminder.effectiveDueMillis ?: Long.MAX_VALUE }
                .thenByDescending { it.reminder.priority.level }
            SortOrder.PRIORITY -> compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenByDescending { it.reminder.priority.level }
                .thenBy { it.reminder.effectiveDueMillis ?: Long.MAX_VALUE }
            SortOrder.TITLE -> compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenBy { it.reminder.title.lowercase() }
            SortOrder.CREATED -> compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenByDescending { it.reminder.createdAtMillis }
        }
        return items.sortedWith(comparator)
    }

    fun quickAdd(parsed: ParsedQuickInput) {
        viewModelScope.launch {
            val defaultId = repository.getDefaultListId()
            val listId = parsed.matchedListId ?: defaultId
            val entity = ReminderEntity(
                listId = listId,
                title = parsed.cleanTitle.ifBlank { "Untitled Reminder" },
                dueAtMillis = parsed.dueAtMillis,
                hasTime = parsed.hasTime,
                priority = parsed.priority,
                isFlagged = parsed.isFlagged,
                recurrence = parsed.recurrence,
                tagsCsv = parsed.tags.joinToString(","),
                estimatedMinutes = parsed.estimatedMinutes
            )
            repository.saveReminder(entity, emptyList())
            _toastEvent.value = ToastAction.Info("Added \"${entity.title}\"")
        }
    }

    fun saveReminder(reminder: ReminderEntity, subtasks: List<SubtaskEntity>) {
        viewModelScope.launch {
            repository.saveReminder(reminder, subtasks)
        }
    }

    fun createFromTemplate(template: ReminderTemplate, activeListId: Long?) {
        viewModelScope.launch {
            val settings = settingsStore.settings.value
            val listId = activeListId ?: repository.getDefaultListId()
            val due = DateFormatters.presetMillis(
                template.dayOffset,
                (settings.defaultAlertHour + template.defaultHourOffset).coerceIn(8, 20),
                0
            )
            val entity = ReminderEntity(
                listId = listId,
                title = template.title,
                notes = template.defaultNotes,
                dueAtMillis = due,
                hasTime = true,
                priority = template.priority,
                recurrence = template.recurrence,
                estimatedMinutes = template.estimatedMinutes,
                tagsCsv = template.tags.joinToString(",")
            )
            val subtasks = template.subtasks.mapIndexed { i, title ->
                SubtaskEntity(reminderId = 0, title = title, sortOrder = i)
            }
            repository.saveReminder(entity, subtasks)
            _toastEvent.value = ToastAction.Info("Created from template: ${template.title}")
        }
    }

    fun toggleComplete(item: ReminderWithSubtasks) {
        viewModelScope.launch {
            when (val outcome = repository.toggleComplete(item.reminder.id)) {
                is CompleteOutcome.Completed -> {
                    val msg = if (outcome.spawnedRecurringId != null) {
                        "Completed · Next scheduled"
                    } else {
                        "Marked complete"
                    }
                    _toastEvent.value = ToastAction.UndoComplete(msg, outcome.previous, outcome.spawnedRecurringId)
                }
                is CompleteOutcome.Uncompleted -> {
                    _toastEvent.value = ToastAction.Info("Reopened reminder")
                }
                CompleteOutcome.None -> Unit
            }
        }
    }

    fun undoToastAction(action: ToastAction) {
        viewModelScope.launch {
            when (action) {
                is ToastAction.UndoComplete -> repository.undoComplete(action.previous, action.spawnedRecurringId)
                is ToastAction.UndoDelete -> repository.restoreReminder(action.deleted)
                is ToastAction.Info -> Unit
            }
            _toastEvent.value = null
        }
    }

    fun dismissToast() {
        _toastEvent.value = null
    }

    fun toggleFlag(reminderId: Long) {
        viewModelScope.launch {
            repository.toggleFlag(reminderId)
        }
    }

    fun snoozeReminder(reminderId: Long, untilMillis: Long) {
        viewModelScope.launch {
            repository.snoozeReminder(reminderId, untilMillis)
            _toastEvent.value = ToastAction.Info("Snoozed until ${DateFormatters.formatDueLabel(untilMillis, true)}")
        }
    }

    fun rescheduleAllToToday(items: List<ReminderWithSubtasks>) {
        viewModelScope.launch {
            val s = settingsStore.settings.value
            val target = DateFormatters.presetMillis(0, maxOf(s.defaultAlertHour, 10), 0).let {
                if (it < System.currentTimeMillis()) System.currentTimeMillis() + 3_600_000L else it
            }
            items.forEach { repository.snoozeReminder(it.reminder.id, target) }
            _toastEvent.value = ToastAction.Info("Moved ${items.size} overdue items to Today")
        }
    }

    fun deleteReminder(item: ReminderWithSubtasks) {
        viewModelScope.launch {
            repository.deleteReminder(item.reminder.id)
            _toastEvent.value = ToastAction.UndoDelete("Deleted \"${item.reminder.title}\"", item)
        }
    }

    fun deleteReminderById(id: Long) {
        val item = uiState.value.reminders.find { it.reminder.id == id }
        if (item != null) {
            deleteReminder(item)
        } else {
            viewModelScope.launch { repository.deleteReminder(id) }
        }
    }

    fun saveList(list: ReminderListEntity) {
        viewModelScope.launch {
            repository.saveList(list)
        }
    }

    fun deleteList(list: ReminderListEntity) {
        viewModelScope.launch {
            repository.deleteList(list)
            _toastEvent.value = ToastAction.Info("Deleted list \"${list.name}\"")
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        settingsStore.update(transform)
        scheduler.scheduleMorningBrief(settingsStore.settings.value)
    }

    fun clearCompleted() {
        viewModelScope.launch {
            repository.clearCompleted()
            _toastEvent.value = ToastAction.Info("Cleared completed reminders")
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            _toastEvent.value = ToastAction.Info("Added sample executive reminders")
        }
    }

    fun exportBackupJson() {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            _shareJsonEvent.emit(json)
        }
    }

    fun saveClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.saveClient(client)
            _toastEvent.value = ToastAction.Info("Saved client \"${client.name}\"")
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
            _toastEvent.value = ToastAction.Info("Removed client \"${client.name}\"")
        }
    }

    fun cycleInvoiceStatus(reminderId: Long) {
        viewModelScope.launch {
            repository.cycleInvoiceStatus(reminderId)
        }
    }

    fun triageOverdueToToday() {
        viewModelScope.launch {
            val s = settingsStore.settings.value
            val count = repository.rescheduleOverdueToToday(s.defaultAlertHour, s.defaultAlertMinute)
            if (count > 0) {
                _toastEvent.value = ToastAction.Info("Rescheduled $count overdue items to Today")
            }
        }
    }
}
