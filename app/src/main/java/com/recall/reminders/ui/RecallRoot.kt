package com.recall.reminders.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.recall.reminders.data.ReminderEntity
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.SmartListType
import com.recall.reminders.data.SortOrder
import com.recall.reminders.ui.components.CommandPaletteSheet
import com.recall.reminders.ui.components.FocusTimerSheet
import com.recall.reminders.ui.components.ListEditorSheet
import com.recall.reminders.ui.components.QuickActionType
import com.recall.reminders.ui.components.QuickCaptureSheet
import com.recall.reminders.ui.components.ReminderDetailSheet
import com.recall.reminders.ui.components.SnoozeSheet
import com.recall.reminders.ui.components.TemplatesSheet
import com.recall.reminders.ui.components.WeeklyReviewSheet
import com.recall.reminders.ui.screens.AgendaScreen
import com.recall.reminders.ui.screens.ClientsScreen
import com.recall.reminders.ui.screens.HomeScreen
import com.recall.reminders.ui.screens.ReminderListScreen
import com.recall.reminders.ui.screens.SearchScreen
import com.recall.reminders.ui.screens.SettingsScreen
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.tintColor
import kotlinx.coroutines.delay

sealed interface RecallRoute {
    data object Home : RecallRoute
    data object TodayTab : RecallRoute
    data object AgendaTab : RecallRoute
    data object ClientsTab : RecallRoute
    data class SearchTab(val initialQuery: String = "") : RecallRoute
    data class SmartList(val type: SmartListType) : RecallRoute
    data class CustomList(val listId: Long) : RecallRoute
    data object Settings : RecallRoute
}

@Composable
fun RecallRoot(
    viewModel: MainViewModel,
    openReminderIdFromNotification: Long? = null,
    onConsumeNotificationReminder: () -> Unit = {},
    openQuickCaptureFromExternal: Boolean = false,
    quickCaptureInitialText: String = "",
    onConsumeExternalQuickCapture: () -> Unit = {},
    notificationsGranted: Boolean,
    onRequestNotifications: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val toast by viewModel.toastEvent.collectAsStateWithLifecycle()
    val c = RecallTheme.colors
    val context = LocalContext.current

    var route by remember { mutableStateOf<RecallRoute>(RecallRoute.Home) }
    var isNavigatingBack by remember { mutableStateOf(false) }
    var sortOrder by remember { mutableStateOf(SortOrder.SMART) }
    var showCompleted by remember { mutableStateOf(false) }

    fun navigateTo(next: RecallRoute) {
        isNavigatingBack = false
        route = next
    }

    fun navigateBackToHome() {
        isNavigatingBack = true
        route = RecallRoute.Home
    }

    BackHandler(enabled = route !is RecallRoute.Home) {
        navigateBackToHome()
    }

    // Sheets & dialogs
    var showQuickCapture by remember { mutableStateOf(false) }
    var quickCapturePrefill by remember { mutableStateOf("") }
    var detailSheetTarget by remember { mutableStateOf<Pair<ReminderWithSubtasks?, ReminderEntity?>?>(null) }
    var snoozeTarget by remember { mutableStateOf<ReminderEntity?>(null) }
    var focusTarget by remember { mutableStateOf<ReminderEntity?>(null) }
    var listEditorTarget by remember { mutableStateOf<Pair<Boolean, ReminderListEntity?>>(false to null) }
    var showTemplates by remember { mutableStateOf(false) }
    var showWeeklyReview by remember { mutableStateOf(false) }
    var showCommandPalette by remember { mutableStateOf(false) }
    var deleteConfirmTarget by remember { mutableStateOf<ReminderWithSubtasks?>(null) }

    LaunchedEffect(openQuickCaptureFromExternal, quickCaptureInitialText) {
        if (openQuickCaptureFromExternal) {
            quickCapturePrefill = quickCaptureInitialText
            showQuickCapture = true
            onConsumeExternalQuickCapture()
        }
    }

    // Open reminder if launched from notification
    LaunchedEffect(openReminderIdFromNotification, state.reminders) {
        if (openReminderIdFromNotification != null && openReminderIdFromNotification > 0) {
            val found = state.reminders.find { it.reminder.id == openReminderIdFromNotification }
            if (found != null) {
                detailSheetTarget = found to null
                onConsumeNotificationReminder()
            }
        }
    }

    // Handle JSON backup share sheet
    LaunchedEffect(Unit) {
        viewModel.shareJsonEvent.collect { json ->
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "Recall Reminders Backup")
                putExtra(Intent.EXTRA_TEXT, json)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Export Recall Backup"))
        }
    }

    // Auto-dismiss undo toast
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(3600L)
            viewModel.dismissToast()
        }
    }

    val statusPadding = WindowInsets.statusBars.asPaddingValues()
    val navPadding = WindowInsets.navigationBars.asPaddingValues()
    val contentPadding = PaddingValues(
        top = statusPadding.calculateTopPadding(),
        bottom = navPadding.calculateBottomPadding()
    )

    val activeCustomListId = (route as? RecallRoute.CustomList)?.listId

    fun handleQuickAction(type: QuickActionType, value: String) {
        runCatching {
            when (type) {
                QuickActionType.CALL -> {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$value")))
                }
                QuickActionType.EMAIL -> {
                    context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$value")))
                }
                QuickActionType.URL -> {
                    val safe = if (value.startsWith("http://") || value.startsWith("https://")) value else "https://$value"
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
                }
            }
        }.onFailure { error: Throwable ->
            if (error is ActivityNotFoundException) {
                // Ignore safely if no handler installed
            }
        }
    }

    fun requestDelete(item: ReminderWithSubtasks) {
        if (state.settings.confirmDelete) {
            deleteConfirmTarget = item
        } else {
            viewModel.deleteReminder(item)
        }
    }

    val showBottomBar = route !is RecallRoute.Settings

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        AnimatedContent(
            targetState = route,
            transitionSpec = {
                val isPush = targetState is RecallRoute.SmartList ||
                    targetState is RecallRoute.CustomList ||
                    targetState is RecallRoute.Settings ||
                    targetState is RecallRoute.SearchTab
                val isPop = isNavigatingBack || (
                    (initialState is RecallRoute.SmartList ||
                        initialState is RecallRoute.CustomList ||
                        initialState is RecallRoute.Settings ||
                        initialState is RecallRoute.SearchTab) &&
                        targetState is RecallRoute.Home
                )
                when {
                    isPop -> {
                        (slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { -it / 3 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(300, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(220)))
                    }
                    isPush -> {
                        (slideInHorizontally(tween(320, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(320, easing = FastOutSlowInEasing)) { -it / 3 } + fadeOut(tween(180)))
                    }
                    else -> {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    }
                }
            },
            label = "ios_route_transition"
        ) { current ->
            when (current) {
                RecallRoute.Home -> HomeScreen(
                    lists = state.lists,
                    stats = state.stats,
                    userName = state.settings.userName,
                    showMorningBrief = state.settings.showMorningBriefCard,
                    contentPadding = contentPadding,
                    onOpenSmartList = {
                        showCompleted = it == SmartListType.COMPLETED
                        navigateTo(RecallRoute.SmartList(it))
                    },
                    onOpenList = { list ->
                        showCompleted = false
                        navigateTo(RecallRoute.CustomList(list.id))
                    },
                    onEditList = { list -> listEditorTarget = true to list },
                    onOpenTag = { tag -> navigateTo(RecallRoute.SearchTab("#$tag")) },
                    onAddList = { listEditorTarget = true to null },
                    onOpenTemplates = { showTemplates = true },
                    onOpenSettings = { navigateTo(RecallRoute.Settings) },
                    onOpenQuickCapture = {
                        quickCapturePrefill = ""
                        showQuickCapture = true
                    },
                    onOpenSearch = { navigateTo(RecallRoute.SearchTab()) },
                    onOpenWeeklyReview = { showWeeklyReview = true },
                    onOpenCommandPalette = { showCommandPalette = true }
                )

                RecallRoute.TodayTab -> ReminderListScreen(
                    title = "Today",
                    accentColor = c.blue,
                    items = viewModel.filterForSmartList(SmartListType.TODAY, state.reminders, sortOrder),
                    allLists = state.lists,
                    showBackButton = false,
                    showListTag = true,
                    sortOrder = sortOrder,
                    showCompleted = showCompleted,
                    editableList = null,
                    contentPadding = contentPadding,
                    onBack = { navigateBackToHome() },
                    onChangeSort = { sortOrder = it },
                    onToggleShowCompleted = { showCompleted = !showCompleted },
                    onToggleComplete = { viewModel.toggleComplete(it) },
                    onOpenDetail = { detailSheetTarget = it to null },
                    onToggleFlag = { viewModel.toggleFlag(it) },
                    onSnooze = { snoozeTarget = it.reminder },
                    onDelete = { requestDelete(it) },
                    onFocus = { focusTarget = it.reminder },
                    onQuickAction = ::handleQuickAction,
                    onAddNew = { showQuickCapture = true },
                    onRescheduleOverdueToToday = { viewModel.rescheduleAllToToday(it) }
                )

                is RecallRoute.SmartList -> {
                    val smartShowCompleted = if (current.type == SmartListType.COMPLETED) true else showCompleted
                    ReminderListScreen(
                        title = current.type.title,
                        accentColor = current.type.tintColor(),
                        items = viewModel.filterForSmartList(current.type, state.reminders, sortOrder),
                        allLists = state.lists,
                        showBackButton = true,
                        showListTag = true,
                        sortOrder = sortOrder,
                        showCompleted = smartShowCompleted,
                        editableList = null,
                        contentPadding = contentPadding,
                        onBack = { navigateBackToHome() },
                        onChangeSort = { sortOrder = it },
                        onToggleShowCompleted = { showCompleted = !showCompleted },
                        onToggleComplete = { viewModel.toggleComplete(it) },
                        onOpenDetail = { detailSheetTarget = it to null },
                        onToggleFlag = { viewModel.toggleFlag(it) },
                        onSnooze = { snoozeTarget = it.reminder },
                        onDelete = { requestDelete(it) },
                        onFocus = { focusTarget = it.reminder },
                        onQuickAction = ::handleQuickAction,
                        onAddNew = { showQuickCapture = true },
                        onRescheduleOverdueToToday = { viewModel.rescheduleAllToToday(it) }
                    )
                }

                is RecallRoute.CustomList -> {
                    val list = state.lists.find { it.id == current.listId }
                    if (list == null) {
                        route = RecallRoute.Home
                    } else {
                        ReminderListScreen(
                            title = list.name,
                            accentColor = c.accent(list.colorKey),
                            items = viewModel.filterForList(list.id, state.reminders, sortOrder),
                            allLists = state.lists,
                            showBackButton = true,
                            showListTag = false,
                            sortOrder = sortOrder,
                            showCompleted = showCompleted,
                            editableList = list,
                            contentPadding = contentPadding,
                            onBack = { navigateBackToHome() },
                            onChangeSort = { sortOrder = it },
                            onToggleShowCompleted = { showCompleted = !showCompleted },
                            onToggleComplete = { viewModel.toggleComplete(it) },
                            onOpenDetail = { detailSheetTarget = it to null },
                            onToggleFlag = { viewModel.toggleFlag(it) },
                            onSnooze = { snoozeTarget = it.reminder },
                            onDelete = { requestDelete(it) },
                            onFocus = { focusTarget = it.reminder },
                            onQuickAction = ::handleQuickAction,
                            onAddNew = {
                                detailSheetTarget = null to ReminderEntity(listId = list.id, title = "")
                            },
                            onRescheduleOverdueToToday = { viewModel.rescheduleAllToToday(it) },
                            onEditList = { listEditorTarget = true to it },
                            onDeleteList = {
                                viewModel.deleteList(it)
                                navigateBackToHome()
                            }
                        )
                    }
                }

                RecallRoute.AgendaTab -> AgendaScreen(
                    allReminders = state.reminders,
                    lists = state.lists,
                    contentPadding = contentPadding,
                    onToggleComplete = { viewModel.toggleComplete(it) },
                    onOpenDetail = { detailSheetTarget = it to null },
                    onToggleFlag = { viewModel.toggleFlag(it) },
                    onSnooze = { snoozeTarget = it.reminder },
                    onDelete = { requestDelete(it) },
                    onFocus = { focusTarget = it.reminder },
                    onQuickAction = ::handleQuickAction
                )

                RecallRoute.ClientsTab -> ClientsScreen(
                    clients = state.clients,
                    reminders = state.reminders,
                    contentPadding = contentPadding,
                    onSaveClient = { viewModel.saveClient(it) },
                    onDeleteClient = { viewModel.deleteClient(it) },
                    onQuickAction = ::handleQuickAction,
                    onNewReminderForClient = { client ->
                        val defaultList = state.lists.firstOrNull()?.id ?: 1L
                        detailSheetTarget = null to ReminderEntity(
                            listId = defaultList,
                            title = "",
                            clientName = if (client.company.isNotBlank()) "${client.name} · ${client.company}" else client.name,
                            phone = client.phone,
                            email = client.email
                        )
                    },
                    onCycleInvoiceStatus = { viewModel.cycleInvoiceStatus(it) },
                    onOpenReminder = { detailSheetTarget = it to null }
                )

                is RecallRoute.SearchTab -> SearchScreen(
                    allReminders = state.reminders,
                    lists = state.lists,
                    initialQuery = current.initialQuery,
                    contentPadding = contentPadding,
                    onToggleComplete = { viewModel.toggleComplete(it) },
                    onOpenDetail = { detailSheetTarget = it to null },
                    onToggleFlag = { viewModel.toggleFlag(it) },
                    onSnooze = { snoozeTarget = it.reminder },
                    onDelete = { requestDelete(it) },
                    onFocus = { focusTarget = it.reminder },
                    onQuickAction = ::handleQuickAction
                )

                RecallRoute.Settings -> SettingsScreen(
                    settings = state.settings,
                    notificationsGranted = notificationsGranted,
                    contentPadding = contentPadding,
                    onBack = { navigateBackToHome() },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onRequestNotifications = onRequestNotifications,
                    onExportJson = { viewModel.exportBackupJson() },
                    onLoadSampleData = { viewModel.loadSampleData() },
                    onClearCompleted = { viewModel.clearCompleted() }
                )
            }
        }

        // Undo / Feedback floating iOS pill toast
        AnimatedVisibility(
            visible = toast != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = navPadding.calculateBottomPadding() + if (showBottomBar) 88.dp else 20.dp,
                    start = 20.dp,
                    end = 20.dp
                )
        ) {
            toast?.let { currentToast ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (c.isDark) Color(0xFF2C2C2E) else Color(0xFF1C1C1E),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = currentToast.message,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = Color.White,
                            maxLines = 1
                        )
                        if (currentToast is ToastAction.UndoComplete || currentToast is ToastAction.UndoDelete) {
                            Text(
                                text = "UNDO",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0A84FF),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.undoToastAction(currentToast) }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Frosted floating iOS-style bottom navigation pill with center Quick-Add button
        if (showBottomBar) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = navPadding.calculateBottomPadding() + 12.dp
                    )
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (c.isDark) 10.dp else 14.dp,
                            shape = RoundedCornerShape(30.dp),
                            ambientColor = Color.Black.copy(alpha = 0.14f),
                            spotColor = Color.Black.copy(alpha = 0.14f)
                        ),
                    shape = RoundedCornerShape(30.dp),
                    color = c.chromeBackground,
                    border = BorderStroke(
                        width = 0.6.dp,
                        color = if (c.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.06f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FloatingTabItem(
                            icon = Icons.Rounded.Dashboard,
                            label = "Lists",
                            selected = route is RecallRoute.Home || route is RecallRoute.SmartList || route is RecallRoute.CustomList,
                            onClick = { navigateBackToHome() },
                            modifier = Modifier.weight(1f)
                        )
                        FloatingTabItem(
                            icon = Icons.Rounded.Today,
                            label = "Today",
                            selected = route is RecallRoute.TodayTab,
                            badgeCount = state.stats.todayCount,
                            onClick = {
                                showCompleted = false
                                navigateTo(RecallRoute.TodayTab)
                            },
                            modifier = Modifier.weight(1f)
                        )
                        // Center Quick Capture "+" button with iOS spring press
                        val addInteraction = remember { MutableInteractionSource() }
                        val addPressed by addInteraction.collectIsPressedAsState()
                        val addScale by animateFloatAsState(
                            targetValue = if (addPressed) 0.90f else 1f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                            label = "add_spring"
                        )
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(50.dp)
                                .graphicsLayer(scaleX = addScale, scaleY = addScale)
                                .shadow(6.dp, CircleShape, ambientColor = c.blue, spotColor = c.blue)
                                .clip(CircleShape)
                                .background(c.blue)
                                .clickable(
                                    interactionSource = addInteraction,
                                    indication = null
                                ) {
                                    quickCapturePrefill = ""
                                    showQuickCapture = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Quick Add Reminder",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        FloatingTabItem(
                            icon = Icons.Rounded.CalendarMonth,
                            label = "Agenda",
                            selected = route is RecallRoute.AgendaTab,
                            onClick = { navigateTo(RecallRoute.AgendaTab) },
                            modifier = Modifier.weight(1f)
                        )
                        FloatingTabItem(
                            icon = Icons.Rounded.Business,
                            label = "Clients",
                            selected = route is RecallRoute.ClientsTab,
                            onClick = { navigateTo(RecallRoute.ClientsTab) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // Bottom Sheets
    if (showQuickCapture) {
        QuickCaptureSheet(
            lists = state.lists,
            activeListId = activeCustomListId,
            defaultHour = state.settings.defaultAlertHour,
            defaultMinute = state.settings.defaultAlertMinute,
            initialText = quickCapturePrefill,
            onDismiss = {
                showQuickCapture = false
                quickCapturePrefill = ""
            },
            onQuickAdd = { parsed -> viewModel.quickAdd(parsed) },
            onExpandFullEditor = { parsed ->
                val defaultList = parsed.matchedListId ?: activeCustomListId ?: state.lists.firstOrNull()?.id ?: 1L
                detailSheetTarget = null to ReminderEntity(
                    listId = defaultList,
                    title = parsed.cleanTitle,
                    dueAtMillis = parsed.dueAtMillis,
                    hasTime = parsed.hasTime,
                    priority = parsed.priority,
                    isFlagged = parsed.isFlagged,
                    recurrence = parsed.recurrence,
                    tagsCsv = parsed.tags.joinToString(","),
                    estimatedMinutes = parsed.estimatedMinutes
                )
            }
        )
    }

    detailSheetTarget?.let { (existing, prefill) ->
        ReminderDetailSheet(
            initial = existing,
            prefill = prefill,
            lists = state.lists,
            defaultListId = activeCustomListId ?: state.lists.firstOrNull()?.id ?: 1L,
            defaultAlertHour = state.settings.defaultAlertHour,
            defaultAlertMinute = state.settings.defaultAlertMinute,
            onDismiss = { detailSheetTarget = null },
            onSave = { entity, subtasks -> viewModel.saveReminder(entity, subtasks) },
            onDelete = if (existing != null) { id -> viewModel.deleteReminderById(id) } else null,
            onStartFocus = { entity -> focusTarget = entity }
        )
    }

    snoozeTarget?.let { target ->
        SnoozeSheet(
            reminder = target,
            defaultHour = state.settings.defaultAlertHour,
            defaultMinute = state.settings.defaultAlertMinute,
            onDismiss = { snoozeTarget = null },
            onSnooze = { millis -> viewModel.snoozeReminder(target.id, millis) }
        )
    }

    focusTarget?.let { target ->
        FocusTimerSheet(
            reminder = target,
            onDismiss = { focusTarget = null },
            onMarkComplete = {
                val found = state.reminders.find { it.reminder.id == target.id }
                if (found != null && !found.reminder.isCompleted) {
                    viewModel.toggleComplete(found)
                }
            }
        )
    }

    if (listEditorTarget.first) {
        ListEditorSheet(
            existing = listEditorTarget.second,
            onDismiss = { listEditorTarget = false to null },
            onSave = { list -> viewModel.saveList(list) }
        )
    }

    if (showTemplates) {
        TemplatesSheet(
            onDismiss = { showTemplates = false },
            onSelectTemplate = { template ->
                viewModel.createFromTemplate(template, activeCustomListId)
            }
        )
    }

    if (showWeeklyReview) {
        WeeklyReviewSheet(
            reminders = state.reminders,
            overdueCount = state.stats.overdueCount,
            onTriageOverdue = { viewModel.triageOverdueToToday() },
            onOpenReminder = { detailSheetTarget = it to null },
            onDismiss = { showWeeklyReview = false }
        )
    }

    if (showCommandPalette) {
        CommandPaletteSheet(
            lists = state.lists,
            reminders = state.reminders,
            clients = state.clients,
            onQuickCapture = {
                quickCapturePrefill = ""
                showQuickCapture = true
            },
            onOpenSmartList = {
                showCompleted = it == SmartListType.COMPLETED
                navigateTo(RecallRoute.SmartList(it))
            },
            onOpenList = { list ->
                showCompleted = false
                navigateTo(RecallRoute.CustomList(list.id))
            },
            onOpenClients = { navigateTo(RecallRoute.ClientsTab) },
            onOpenTemplates = { showTemplates = true },
            onOpenReminder = { detailSheetTarget = it to null },
            onDismiss = { showCommandPalette = false }
        )
    }

    // Confirm delete dialog
    deleteConfirmTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteConfirmTarget = null },
            containerColor = c.surface,
            title = {
                Text(
                    text = "Delete Reminder?",
                    style = MaterialTheme.typography.titleLarge,
                    color = c.labelPrimary
                )
            },
            text = {
                Text(
                    text = "\"${item.reminder.title}\" and its subtasks will be removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.labelSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteReminder(item)
                    deleteConfirmTarget = null
                }) {
                    Text("Delete", color = c.red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmTarget = null }) {
                    Text("Cancel", color = c.blue)
                }
            }
        )
    }
}

@Composable
private fun FloatingTabItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = RecallTheme.colors
    val tint = if (selected) c.blue else c.labelSecondary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(start = 12.dp)
                        .clip(CircleShape)
                        .background(c.red)
                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = tint
        )
    }
}
