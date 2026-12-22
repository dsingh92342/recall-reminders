package com.recall.reminders.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.recall.reminders.data.ReminderEntity
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.theme.RecallTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SnoozeSheet(
    reminder: ReminderEntity,
    defaultHour: Int,
    defaultMinute: Int,
    onDismiss: () -> Unit,
    onSnooze: (Long) -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val now = System.currentTimeMillis()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(c.labelTertiary.copy(alpha = 0.6f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Snooze",
                style = MaterialTheme.typography.headlineMedium,
                color = c.labelPrimary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Text(
                text = reminder.title,
                style = MaterialTheme.typography.bodyMedium,
                color = c.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(12.dp))

            IosGroupedCard {
                val options = listOf(
                    Triple("In 15 minutes", now + 15 * 60_000L, Icons.Rounded.Alarm to c.blue),
                    Triple("In 1 hour", now + 60 * 60_000L, Icons.Rounded.Schedule to c.indigo),
                    Triple("In 3 hours", now + 3 * 60 * 60_000L, Icons.Rounded.Schedule to c.purple),
                    Triple("Tonight · 8:00 PM", DateFormatters.presetMillis(0, 20, 0).let { if (it <= now) DateFormatters.presetMillis(1, 20, 0) else it }, Icons.Rounded.Bedtime to c.slate),
                    Triple("Tomorrow · ${DateFormatters.formatHourMinute(defaultHour, defaultMinute)}", DateFormatters.presetMillis(1, defaultHour, defaultMinute), Icons.Rounded.WbSunny to c.orange),
                    Triple("Next Monday · ${DateFormatters.formatHourMinute(defaultHour, defaultMinute)}", DateFormatters.nextMondayMillis(defaultHour, defaultMinute), Icons.Rounded.Weekend to c.green)
                )
                options.forEachIndexed { idx, (label, millis, iconColor) ->
                    IosGroupedRow(
                        title = label,
                        leading = { IosIconBadge(iconColor.first, iconColor.second, size = 30.dp, iconSize = 16.dp) },
                        trailingText = DateFormatters.formatDueLabel(millis, true),
                        showChevron = false,
                        onClick = {
                            onSnooze(millis)
                            onDismiss()
                        }
                    )
                    if (idx < options.lastIndex) IosHairline()
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
