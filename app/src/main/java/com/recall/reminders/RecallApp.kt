package com.recall.reminders

import android.app.Application
import com.recall.reminders.data.RecallDatabase
import com.recall.reminders.data.ReminderRepository
import com.recall.reminders.data.SettingsStore
import com.recall.reminders.notifications.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class RecallApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: RecallDatabase
        private set
    lateinit var scheduler: ReminderScheduler
        private set
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var repository: ReminderRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = RecallDatabase.getInstance(this)
        scheduler = ReminderScheduler(this)
        scheduler.ensureChannels()
        settingsStore = SettingsStore(this)
        repository = ReminderRepository(database, scheduler)

        appScope.launch {
            RecallDatabase.seedIfEmpty(database)
            val defaultId = repository.getDefaultListId()
            if (settingsStore.settings.value.defaultListId <= 0) {
                settingsStore.update { it.copy(defaultListId = defaultId) }
            }
            repository.rescheduleAllPending()
            scheduler.scheduleMorningBrief(settingsStore.settings.value)
        }
    }
}
