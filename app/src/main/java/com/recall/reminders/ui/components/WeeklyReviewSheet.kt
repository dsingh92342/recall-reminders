package com.recall.reminders.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.domain.UrgencyScorer
import com.recall.reminders.ui.theme.RecallTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeeklyReviewSheet(
    reminders: List<ReminderWithSubtasks>,
    overdueCount: Int,
    onTriageOverdue: () -> Unit,
    onOpenReminder: (ReminderWithSubtasks) -> Unit,
    onDismiss: () -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val now = System.currentTimeMillis()
    val weekAgo = now - 7L * 24L * 3600_000L
    val completedThisWeek = reminders.count {
        it.reminder.isCompleted && (it.reminder.completedAtMillis ?: 0L) >= weekAgo
    }
    val openItems = reminders.filter { !it.reminder.isCompleted }
    val totalFocusMinutes = openItems.sumOf { it.reminder.estimatedMinutes }
    val topUrgent = openItems
        .map { it to UrgencyScorer.assess(it.reminder, now) }
        .sortedByDescending { it.second.score }
        .take(3)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = c.gold, modifier = Modifier.size(20.dp))
                    Text(
                        text = "Executive Weekly Review",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = c.labelPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(c.surfaceTertiary)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.labelSecondary, modifier = Modifier.size(16.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.borderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ReviewStat("Done (7d)", completedThisWeek.toString(), c.green)
                    ReviewStat("Open", openItems.size.toString(), c.blue)
                    ReviewStat("Overdue", overdueCount.toString(), if (overdueCount > 0) c.red else c.labelTertiary)
                    ReviewStat("Pipeline", DateFormatters.formatDuration(totalFocusMinutes), c.gold)
                }
            }

            if (overdueCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.red.copy(alpha = 0.14f))
                        .clickable {
                            onTriageOverdue()
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "$overdueCount overdue commitments",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = c.red
                        )
                        Text(
                            text = "Tap to reschedule all overdue items to Today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.labelSecondary
                        )
                    }
                    Icon(Icons.Rounded.ScheduleSend, contentDescription = null, tint = c.red)
                }
            }

            if (topUrgent.isNotEmpty()) {
                Text(
                    text = "HIGHEST URGENCY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp),
                    color = c.gold
                )
                topUrgent.forEach { (item, urgency) ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = c.surface,
                        border = BorderStroke(1.dp, c.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onOpenReminder(item)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.reminder.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = c.labelPrimary
                                )
                                if (item.reminder.clientName.isNotBlank()) {
                                    Text(
                                        text = item.reminder.clientName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.labelSecondary
                                    )
                                }
                            }
                            IosPillChip(
                                text = "${urgency.label} · ${urgency.score}",
                                color = if (urgency.score >= 75) c.red else c.gold
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ReviewStat(label: String, value: String, color: Color) {
    val c = RecallTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontFeatureSettings = "tnum"),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = c.labelSecondary)
    }
}
