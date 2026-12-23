package com.recall.reminders

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.recall.reminders.data.ThemeMode
import com.recall.reminders.notifications.ReminderScheduler
import com.recall.reminders.ui.MainViewModel
import com.recall.reminders.ui.RecallRoot
import com.recall.reminders.ui.theme.RecallTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private val notificationReminderId = mutableStateOf<Long?>(null)
    private val quickCaptureSeedText = mutableStateOf<String?>(null)
    private val openQuickCaptureTrigger = mutableStateOf(false)

    companion object {
        const val EXTRA_OPEN_QUICK_CAPTURE = "extra_open_quick_capture"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readDeepLink(intent)

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = when (state.settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(effectiveDark) {
                val style = if (effectiveDark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            var notificationsGranted by remember {
                mutableStateOf(hasNotificationPermission())
            }
            val permissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                notificationsGranted = granted
            }

            RecallTheme(themeMode = state.settings.themeMode) {
                RecallRoot(
                    viewModel = viewModel,
                    openReminderIdFromNotification = notificationReminderId.value,
                    onConsumeNotificationReminder = { notificationReminderId.value = null },
                    openQuickCaptureFromExternal = openQuickCaptureTrigger.value,
                    quickCaptureInitialText = quickCaptureSeedText.value.orEmpty(),
                    onConsumeExternalQuickCapture = {
                        openQuickCaptureTrigger.value = false
                        quickCaptureSeedText.value = null
                    },
                    notificationsGranted = notificationsGranted,
                    onRequestNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        readDeepLink(intent)
    }

    private fun readDeepLink(intent: Intent?) {
        val id = intent?.getLongExtra(ReminderScheduler.EXTRA_REMINDER_ID, -1L) ?: -1L
        if (id > 0) {
            notificationReminderId.value = id
        }
        if (intent?.getBooleanExtra(EXTRA_OPEN_QUICK_CAPTURE, false) == true) {
            openQuickCaptureTrigger.value = true
        }
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)?.trim()
            if (!shared.isNullOrBlank()) {
                quickCaptureSeedText.value = shared
                openQuickCaptureTrigger.value = true
            }
        }
    }

    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}
