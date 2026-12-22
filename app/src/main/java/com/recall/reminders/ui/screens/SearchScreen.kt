package com.recall.reminders.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosHairline
import com.recall.reminders.ui.components.IosPillChip
import com.recall.reminders.ui.components.IosSectionHeader
import com.recall.reminders.ui.components.IosSegmentedControl
import com.recall.reminders.ui.components.QuickActionType
import com.recall.reminders.ui.components.SwipeableReminderRow
import com.recall.reminders.ui.theme.RecallTheme

private enum class SearchFilter(val label: String) {
    ALL("All"),
    OPEN("Open"),
    OVERDUE("Overdue"),
    FLAGGED("Flagged"),
    DONE("Done")
}

@Composable
fun SearchScreen(
    allReminders: List<ReminderWithSubtasks>,
    lists: List<ReminderListEntity>,
    initialQuery: String = "",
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
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    val listMap = remember(lists) { lists.associateBy { it.id } }

    val availableTags = remember(allReminders) {
        allReminders.flatMap { it.reminder.tags }.distinct().sorted()
    }
    val availableClients = remember(allReminders) {
        allReminders.map { it.reminder.clientName }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val results = remember(allReminders, query, filter) {
        val q = query.trim().removePrefix("#").lowercase()
        allReminders.filter { item ->
            val r = item.reminder
            val passesFilter = when (filter) {
                SearchFilter.ALL -> true
                SearchFilter.OPEN -> !r.isCompleted
                SearchFilter.OVERDUE -> DateFormatters.isOverdue(r.effectiveDueMillis, r.hasTime, r.isCompleted)
                SearchFilter.FLAGGED -> r.isFlagged
                SearchFilter.DONE -> r.isCompleted
            }
            if (!passesFilter) return@filter false
            if (q.isEmpty()) return@filter true
            r.title.lowercase().contains(q) ||
                r.notes.lowercase().contains(q) ||
                r.clientName.lowercase().contains(q) ||
                r.location.lowercase().contains(q) ||
                r.tags.any { it.lowercase().contains(q) } ||
                item.subtasks.any { it.title.lowercase().contains(q) }
        }.sortedWith(
            compareBy<ReminderWithSubtasks> { it.reminder.isCompleted }
                .thenByDescending { it.reminder.priority.level }
                .thenBy { it.reminder.effectiveDueMillis ?: Long.MAX_VALUE }
        )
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Search",
                style = MaterialTheme.typography.displayLarge,
                color = c.labelPrimary,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
        }

        // iOS-style rounded search field
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.surfaceTertiary.copy(alpha = if (c.isDark) 0.7f else 0.85f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = c.labelSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search tasks, clients, #tags, subtasks…",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                            color = c.labelSecondary
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = c.labelPrimary,
                            fontSize = 16.sp
                        ),
                        cursorBrush = SolidColor(c.blue),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(c.labelTertiary)
                            .clickable { query = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = c.surface,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        item {
            IosSegmentedControl(
                items = SearchFilter.entries,
                selectedItem = filter,
                labelProvider = { it.label },
                onSelect = { filter = it }
            )
        }

        // Quick Client / Tag shortcuts when query empty
        if (query.isBlank() && (availableClients.isNotEmpty() || availableTags.isNotEmpty())) {
            if (availableClients.isNotEmpty()) {
                item {
                    Column {
                        IosSectionHeader(text = "Clients & People")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableClients.forEach { client ->
                                IosPillChip(
                                    text = client,
                                    color = c.indigo,
                                    onClick = { query = client }
                                )
                            }
                        }
                    }
                }
            }
            if (availableTags.isNotEmpty()) {
                item {
                    Column {
                        IosSectionHeader(text = "Tags")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            availableTags.forEach { tag ->
                                IosPillChip(
                                    text = tag,
                                    color = c.teal,
                                    icon = Icons.Rounded.Tag,
                                    onClick = { query = "#$tag" }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Results
        item {
            Column {
                IosSectionHeader(
                    text = if (query.isBlank()) "Matches (${results.size})" else "Results (${results.size})"
                )
                if (results.isEmpty()) {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching reminders",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.labelPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Try a client name, #tag, or switch filters",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelSecondary
                            )
                        }
                    }
                } else {
                    IosGroupedCard {
                        results.forEachIndexed { idx, item ->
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
                            if (idx < results.lastIndex) IosHairline(startIndent = 50.dp)
                        }
                    }
                }
            }
        }
    }
}
