package com.recall.reminders.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosHairline
import com.recall.reminders.ui.components.IosSectionHeader
import com.recall.reminders.ui.components.QuickActionType
import com.recall.reminders.ui.components.SwipeableReminderRow
import com.recall.reminders.ui.theme.RecallTheme
import java.util.Calendar

@Composable
fun AgendaScreen(
    allReminders: List<ReminderWithSubtasks>,
    lists: List<ReminderListEntity>,
    contentPadding: PaddingValues,
    onToggleComplete: (ReminderWithSubtasks) -> Unit,
    onOpenDetail: (ReminderWithSubtasks) -> Unit,
    onToggleFlag: (Long) -> Unit,
    onSnooze: (ReminderWithSubtasks) -> Unit,
    onDelete: (ReminderWithSubtasks) -> Unit,
    onFocus: (ReminderWithSubtasks) -> Unit,
    onQuickAction: (QuickActionType, String) -> Unit
) {
    val c = RecallTheme.colors
    val listMap = remember(lists) { lists.associateBy { it.id } }

    // 7-day rolling executive calendar strip
    val days = remember {
        (0..6).map { offset ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, offset)
            }.timeInMillis.let { DateFormatters.startOfDay(it) }
        }
    }
    var selectedDayStart by remember { mutableLongStateOf(days.first()) }

    val openScheduled = remember(allReminders) {
        allReminders.filter { !it.reminder.isCompleted && it.reminder.effectiveDueMillis != null }
    }

    val dayItems = remember(openScheduled, selectedDayStart) {
        openScheduled
            .filter { DateFormatters.isSameDay(it.reminder.effectiveDueMillis!!, selectedDayStart) }
            .sortedBy { it.reminder.effectiveDueMillis }
    }

    val laterItems = remember(openScheduled, days) {
        val afterWeek = DateFormatters.endOfDay(days.last())
        openScheduled
            .filter { it.reminder.effectiveDueMillis!! > afterWeek }
            .sortedBy { it.reminder.effectiveDueMillis }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 104.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                Text(
                    text = DateFormatters.formatMonthYear(selectedDayStart).uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.red
                )
                Text(
                    text = "Agenda",
                    style = MaterialTheme.typography.displayLarge,
                    color = c.labelPrimary
                )
            }
        }

        // Week strip card with dots
        item {
            IosGroupedCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEach { dayStart ->
                        val isSelected = dayStart == selectedDayStart
                        val isToday = DateFormatters.isToday(dayStart)
                        val count = openScheduled.count {
                            DateFormatters.isSameDay(it.reminder.effectiveDueMillis!!, dayStart)
                        }
                        val cal = Calendar.getInstance().apply { timeInMillis = dayStart }
                        val dayNum = cal.get(Calendar.DAY_OF_MONTH)
                        val label = DateFormatters.formatShortWeekday(dayStart).take(3).uppercase()

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isSelected -> c.red
                                        isToday -> c.red.copy(alpha = 0.1f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { selectedDayStart = dayStart }
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else c.labelSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dayNum.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = if (isSelected) Color.White else if (isToday) c.red else c.labelPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(count.coerceAtMost(3)) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.5.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else c.blue)
                                    )
                                }
                                if (count == 0) Spacer(Modifier.height(4.5.dp))
                            }
                        }
                    }
                }
            }
        }

        // Selected day items
        item {
            Column {
                val totalMin = dayItems.sumOf { it.reminder.estimatedMinutes }
                IosSectionHeader(
                    text = DateFormatters.formatDueLabel(selectedDayStart, false),
                    trailing = if (totalMin > 0) "${DateFormatters.formatDuration(totalMin)} total" else "${dayItems.size} items"
                )
                if (dayItems.isEmpty()) {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarToday,
                                contentDescription = null,
                                tint = c.labelTertiary,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Open schedule — nothing due",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelSecondary
                            )
                        }
                    }
                } else {
                    IosGroupedCard {
                        dayItems.forEachIndexed { idx, item ->
                            SwipeableReminderRow(
                                item = item,
                                list = listMap[item.reminder.listId],
                                showListTag = true,
                                onToggleComplete = { onToggleComplete(item) },
                                onOpenDetail = { onOpenDetail(item) },
                                onToggleFlag = { onToggleFlag(item.reminder.id) },
                                onSnooze = { onSnooze(item) },
                                onDelete = { onDelete(item) },
                                onFocus = { onFocus(item) },
                                onQuickAction = onQuickAction
                            )
                            if (idx < dayItems.lastIndex) IosHairline(startIndent = 50.dp)
                        }
                    }
                }
            }
        }

        // Beyond this week
        if (laterItems.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Beyond This Week (${laterItems.size})")
                    IosGroupedCard {
                        laterItems.forEachIndexed { idx, item ->
                            SwipeableReminderRow(
                                item = item,
                                list = listMap[item.reminder.listId],
                                showListTag = true,
                                onToggleComplete = { onToggleComplete(item) },
                                onOpenDetail = { onOpenDetail(item) },
                                onToggleFlag = { onToggleFlag(item.reminder.id) },
                                onSnooze = { onSnooze(item) },
                                onDelete = { onDelete(item) },
                                onFocus = { onFocus(item) },
                                onQuickAction = onQuickAction
                            )
                            if (idx < laterItems.lastIndex) IosHairline(startIndent = 50.dp)
                        }
                    }
                }
            }
        }
    }
}
