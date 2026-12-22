package com.recall.reminders.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.recall.reminders.RecallApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val app = context.applicationContext as? RecallApp ?: return
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    app.repository.rescheduleAllPending()
                    app.scheduler.scheduleMorningBrief(app.settingsStore.settings.value)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
