package com.recall.reminders.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("recall_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private fun load(): UserSettings {
        val themeName = prefs.getString("theme_mode", ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        val sortName = prefs.getString("default_sort", SortOrder.SMART.name) ?: SortOrder.SMART.name
        return UserSettings(
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM),
            defaultListId = prefs.getLong("default_list_id", 1L),
            defaultAlertHour = prefs.getInt("default_alert_hour", 9),
            defaultAlertMinute = prefs.getInt("default_alert_minute", 0),
            morningBriefEnabled = prefs.getBoolean("morning_brief_enabled", true),
            morningBriefHour = prefs.getInt("morning_brief_hour", 8),
            morningBriefMinute = prefs.getInt("morning_brief_minute", 30),
            workStartHour = prefs.getInt("work_start_hour", 9),
            workEndHour = prefs.getInt("work_end_hour", 18),
            hapticsEnabled = prefs.getBoolean("haptics_enabled", true),
            confirmDelete = prefs.getBoolean("confirm_delete", true),
            showCompletedByDefault = prefs.getBoolean("show_completed", false),
            defaultSortOrder = runCatching { SortOrder.valueOf(sortName) }.getOrDefault(SortOrder.SMART),
            showMorningBriefCard = prefs.getBoolean("show_brief_card", true),
            quickCaptureSound = prefs.getBoolean("quick_capture_sound", true),
            userName = prefs.getString("user_name", "Executive") ?: "Executive"
        )
    }

    fun update(transform: (UserSettings) -> UserSettings) {
        val next = transform(_settings.value)
        prefs.edit().apply {
            putString("theme_mode", next.themeMode.name)
            putLong("default_list_id", next.defaultListId)
            putInt("default_alert_hour", next.defaultAlertHour)
            putInt("default_alert_minute", next.defaultAlertMinute)
            putBoolean("morning_brief_enabled", next.morningBriefEnabled)
            putInt("morning_brief_hour", next.morningBriefHour)
            putInt("morning_brief_minute", next.morningBriefMinute)
            putInt("work_start_hour", next.workStartHour)
            putInt("work_end_hour", next.workEndHour)
            putBoolean("haptics_enabled", next.hapticsEnabled)
            putBoolean("confirm_delete", next.confirmDelete)
            putBoolean("show_completed", next.showCompletedByDefault)
            putString("default_sort", next.defaultSortOrder.name)
            putBoolean("show_brief_card", next.showMorningBriefCard)
            putBoolean("quick_capture_sound", next.quickCaptureSound)
            putString("user_name", next.userName)
        }.apply()
        _settings.value = next
    }
}
