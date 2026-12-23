package com.recall.reminders.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.recall.reminders.MainActivity
import com.recall.reminders.R
import com.recall.reminders.data.RecallDatabase
import com.recall.reminders.domain.DateFormatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RecallWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = RecallDatabase.getInstance(context)
                val all = db.reminderDao().getAllWithSubtasks()
                val open = all.filter { !it.reminder.isCompleted }
                val todayOrOverdue = open.filter {
                    val d = it.reminder.effectiveDueMillis
                    d != null && (DateFormatters.isToday(d) || DateFormatters.isOverdue(d, it.reminder.hasTime, false))
                }.sortedBy { it.reminder.effectiveDueMillis ?: Long.MAX_VALUE }

                val summary = if (todayOrOverdue.isEmpty()) {
                    "All clear today"
                } else {
                    "${todayOrOverdue.size} priority ${if (todayOrOverdue.size == 1) "item" else "items"} today"
                }

                val lines = todayOrOverdue.take(3).joinToString("\n") { "• ${it.reminder.title}" }
                    .ifBlank { "Tap + Quick Add to capture a task or follow-up." }

                val openAppIntent = PendingIntent.getActivity(
                    context,
                    100,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val quickAddIntent = PendingIntent.getActivity(
                    context,
                    101,
                    Intent(context, MainActivity::class.java).apply {
                        putExtra(MainActivity.EXTRA_OPEN_QUICK_CAPTURE, true)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                appWidgetIds.forEach { widgetId ->
                    val views = RemoteViews(context.packageName, R.layout.widget_recall).apply {
                        setTextViewText(R.id.widget_summary, summary)
                        setTextViewText(R.id.widget_items, lines)
                        setOnClickPendingIntent(R.id.widget_root, openAppIntent)
                        setOnClickPendingIntent(R.id.widget_quick_add, quickAddIntent)
                    }
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
