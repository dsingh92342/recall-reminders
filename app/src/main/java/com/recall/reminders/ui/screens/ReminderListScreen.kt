package com.recall.reminders.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.SortOrder
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosHairline
import com.recall.reminders.ui.components.IosSectionHeader
import com.recall.reminders.ui.components.QuickActionType
import com.recall.reminders.ui.components.SwipeableReminderRow
import com.recall.reminders.ui.theme.RecallTheme

@Composable
fun ReminderListScreen(
    title: String,
    accentColor: Color,
    items: List<ReminderWithSubtasks>,
    allLists: List<ReminderListEntity>,
    showBackButton: Boolean,
    showListTag: Boolean,
    sortOrder: SortOrder,
    showCompleted: Boolean,
    editableList: ReminderListEntity?,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onChangeSort: (SortOrder) -> Unit,
    onToggleShowCompleted: () -> Unit,
    onToggleComplete: (ReminderWithSubtasks) -> Unit,
    onOpenDetail: (ReminderWithSubtasks) -> Unit,
    onToggleFlag: (Long) -> Unit,
    onSnooze: (ReminderWithSubtasks) -> Unit,
    onDelete: (ReminderWithSubtasks) -> Unit,
    onFocus: (ReminderWithSubtasks) -> Unit,
    onQuickAction: (QuickActionType, String) -> Unit,
    onAddNew: () -> Unit,
    onRescheduleOverdueToToday: (List<ReminderWithSubtasks>) -> Unit,
    onEditList: ((ReminderListEntity) -> Unit)? = null,
    onDeleteList: ((ReminderListEntity) -> Unit)? = null
) {
    val c = RecallTheme.colors
    var showMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    val listMap = remember(allLists) { allLists.associateBy { it.id } }

    val activeItems = remember(items) { items.filter { !it.reminder.isCompleted } }
    val completedItems = remember(items) { items.filter { it.reminder.isCompleted } }

    val overdueItems = remember(activeItems) {
        activeItems.filter { DateFormatters.isOverdue(it.reminder.effectiveDueMillis, it.reminder.hasTime, false) }
    }
    val todayItems = remember(activeItems) {
        activeItems.filter {
            val d = it.reminder.effectiveDueMillis
            d != null && DateFormatters.isToday(d) && !DateFormatters.isOverdue(d, it.reminder.hasTime, false)
        }
    }
    val upcomingItems = remember(activeItems) {
        activeItems.filter {
            val d = it.reminder.effectiveDueMillis
            d != null && !DateFormatters.isToday(d) && !DateFormatters.isOverdue(d, it.reminder.hasTime, false)
        }
    }
    val anytimeItems = remember(activeItems) {
        activeItems.filter { it.reminder.effectiveDueMillis == null }
    }

    val listState = rememberLazyListState()
    val isCollapsed by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 90
        }
    }
    val inlineAlpha by animateFloatAsState(
        targetValue = if (isCollapsed) 1f else 0f,
        animationSpec = spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow),
        label = "swiftui_nav_title"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        // Sticky SwiftUI NavigationStack Toolbar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isCollapsed) c.chromeBackground else c.background)
                .padding(top = contentPadding.calculateTopPadding() + 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (showBackButton) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onBack)
                            .padding(end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Back",
                            tint = c.blue,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Lists",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = c.blue
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 80.dp)
                        .alpha(inlineAlpha)
                )

                Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c.surface)
                                .clickable { showSortMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sort,
                                contentDescription = "Sort",
                                tint = c.blue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(c.surface)
                                .clickable { showMenu = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "More",
                                tint = c.blue,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (order == sortOrder) "✓ ${order.label}" else order.label,
                                        fontWeight = if (order == sortOrder) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    onChangeSort(order)
                                    showSortMenu = false
                                }
                            )
                        }
                    }

                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text(if (showCompleted) "Hide Completed" else "Show Completed (${completedItems.size})") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (showCompleted) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                onToggleShowCompleted()
                                showMenu = false
                            }
                        )
                        if (editableList != null && onEditList != null) {
                            DropdownMenuItem(
                                text = { Text("Edit List Appearance") },
                                onClick = {
                                    onEditList(editableList)
                                    showMenu = false
                                }
                            )
                        }
                        if (editableList != null && !editableList.isDefault && onDeleteList != null) {
                            DropdownMenuItem(
                                text = { Text("Delete List", color = c.red) },
                                onClick = {
                                    onDeleteList(editableList)
                                    showMenu = false
                                }
                            )
                        }
                    }
                }
            }
            if (isCollapsed) {
                IosHairline(startIndent = 0.dp)
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = contentPadding.calculateBottomPadding() + 104.dp,
                start = 16.dp,
                end = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

        // Large Colored Title + Count
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 33.sp),
                    color = accentColor
                )
                Text(
                    text = activeItems.size.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.labelSecondary
                )
            }
        }

        // Empty State
        if (activeItems.isEmpty() && (!showCompleted || completedItems.isEmpty())) {
            item {
                IosGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 44.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            tint = accentColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "All Clear",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = c.labelPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "No open reminders here. Tap below to add one in seconds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.labelSecondary
                        )
                    }
                }
            }
        }

        // Grouped Sections
        if (overdueItems.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(
                        text = "Overdue (${overdueItems.size})",
                        trailing = "Move to Today",
                        trailingColor = c.red,
                        onTrailingClick = { onRescheduleOverdueToToday(overdueItems) }
                    )
                    ReminderGroupCard(
                        items = overdueItems,
                        listMap = listMap,
                        showListTag = showListTag,
                        onToggleComplete = onToggleComplete,
                        onOpenDetail = onOpenDetail,
                        onToggleFlag = onToggleFlag,
                        onSnooze = onSnooze,
                        onDelete = onDelete,
                        onFocus = onFocus,
                        onQuickAction = onQuickAction
                    )
                }
            }
        }

        if (todayItems.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Today")
                    ReminderGroupCard(
                        items = todayItems,
                        listMap = listMap,
                        showListTag = showListTag,
                        onToggleComplete = onToggleComplete,
                        onOpenDetail = onOpenDetail,
                        onToggleFlag = onToggleFlag,
                        onSnooze = onSnooze,
                        onDelete = onDelete,
                        onFocus = onFocus,
                        onQuickAction = onQuickAction
                    )
                }
            }
        }

        if (upcomingItems.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Upcoming")
                    ReminderGroupCard(
                        items = upcomingItems,
                        listMap = listMap,
                        showListTag = showListTag,
                        onToggleComplete = onToggleComplete,
                        onOpenDetail = onOpenDetail,
                        onToggleFlag = onToggleFlag,
                        onSnooze = onSnooze,
                        onDelete = onDelete,
                        onFocus = onFocus,
                        onQuickAction = onQuickAction
                    )
                }
            }
        }

        if (anytimeItems.isNotEmpty()) {
            item {
                Column {
                    if (overdueItems.isNotEmpty() || todayItems.isNotEmpty() || upcomingItems.isNotEmpty()) {
                        IosSectionHeader(text = "Anytime")
                    }
                    ReminderGroupCard(
                        items = anytimeItems,
                        listMap = listMap,
                        showListTag = showListTag,
                        onToggleComplete = onToggleComplete,
                        onOpenDetail = onOpenDetail,
                        onToggleFlag = onToggleFlag,
                        onSnooze = onSnooze,
                        onDelete = onDelete,
                        onFocus = onFocus,
                        onQuickAction = onQuickAction
                    )
                }
            }
        }

        // Inline "+ New Reminder" row just like iOS Reminders
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAddNew)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "New Reminder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = accentColor
                )
            }
        }

        // Completed section
        if (showCompleted && completedItems.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Completed (${completedItems.size})")
                    ReminderGroupCard(
                        items = completedItems,
                        listMap = listMap,
                        showListTag = showListTag,
                        onToggleComplete = onToggleComplete,
                        onOpenDetail = onOpenDetail,
                        onToggleFlag = onToggleFlag,
                        onSnooze = onSnooze,
                        onDelete = onDelete,
                        onFocus = onFocus,
                        onQuickAction = onQuickAction
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun ReminderGroupCard(
    items: List<ReminderWithSubtasks>,
    listMap: Map<Long, ReminderListEntity>,
    showListTag: Boolean,
    onToggleComplete: (ReminderWithSubtasks) -> Unit,
    onOpenDetail: (ReminderWithSubtasks) -> Unit,
    onToggleFlag: (Long) -> Unit,
    onSnooze: (ReminderWithSubtasks) -> Unit,
    onDelete: (ReminderWithSubtasks) -> Unit,
    onFocus: (ReminderWithSubtasks) -> Unit,
    onQuickAction: (QuickActionType, String) -> Unit
) {
    IosGroupedCard {
        items.forEachIndexed { idx, item ->
            SwipeableReminderRow(
                item = item,
                list = listMap[item.reminder.listId],
                showListTag = showListTag,
                onToggleComplete = { onToggleComplete(item) },
                onOpenDetail = { onOpenDetail(item) },
                onToggleFlag = { onToggleFlag(item.reminder.id) },
                onSnooze = { onSnooze(item) },
                onDelete = { onDelete(item) },
                onFocus = { onFocus(item) },
                onQuickAction = onQuickAction
            )
            if (idx < items.lastIndex) {
                IosHairline(startIndent = 50.dp)
            }
        }
    }
}
