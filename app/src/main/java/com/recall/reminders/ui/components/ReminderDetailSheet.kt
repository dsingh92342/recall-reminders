package com.recall.reminders.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.EarlyAlert
import com.recall.reminders.data.InvoiceStatus
import com.recall.reminders.data.Priority
import com.recall.reminders.data.TaskStatus
import com.recall.reminders.data.Recurrence
import com.recall.reminders.data.ReminderEntity
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.SubtaskEntity
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.listIconVector
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderDetailSheet(
    initial: ReminderWithSubtasks?,
    prefill: ReminderEntity? = null,
    lists: List<ReminderListEntity>,
    defaultListId: Long,
    defaultAlertHour: Int,
    defaultAlertMinute: Int,
    onDismiss: () -> Unit,
    onSave: (ReminderEntity, List<SubtaskEntity>) -> Unit,
    onDelete: ((Long) -> Unit)? = null,
    onStartFocus: ((ReminderEntity) -> Unit)? = null
) {
    val c = RecallTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val seed = initial?.reminder ?: prefill ?: ReminderEntity(listId = defaultListId, title = "")
    val isEditing = initial != null && initial.reminder.id != 0L

    var title by remember(seed) { mutableStateOf(seed.title) }
    var notes by remember(seed) { mutableStateOf(seed.notes) }
    var selectedListId by remember(seed) {
        mutableLongStateOf(
            lists.find { it.id == seed.listId }?.id ?: lists.firstOrNull()?.id ?: defaultListId
        )
    }
    var hasDate by remember(seed) { mutableStateOf(seed.dueAtMillis != null) }
    var dueMillis by remember(seed) {
        mutableLongStateOf(
            seed.dueAtMillis ?: DateFormatters.presetMillis(0, defaultAlertHour, defaultAlertMinute)
        )
    }
    var hasTime by remember(seed) { mutableStateOf(seed.hasTime) }
    var priority by remember(seed) { mutableStateOf(seed.priority) }
    var isFlagged by remember(seed) { mutableStateOf(seed.isFlagged) }
    var recurrence by remember(seed) { mutableStateOf(seed.recurrence) }
    var earlyAlertMin by remember(seed) { mutableIntStateOf(seed.earlyAlertMinutes) }
    var clientName by remember(seed) { mutableStateOf(seed.clientName) }
    var phone by remember(seed) { mutableStateOf(seed.phone) }
    var email by remember(seed) { mutableStateOf(seed.email) }
    var url by remember(seed) { mutableStateOf(seed.url) }
    var location by remember(seed) { mutableStateOf(seed.location) }
    var tagsText by remember(seed) { mutableStateOf(seed.tagsCsv) }
    var estimatedMinutes by remember(seed) { mutableIntStateOf(seed.estimatedMinutes) }
    var invoiceAmountText by remember(seed) {
        mutableStateOf(if (seed.invoiceAmount > 0) seed.invoiceAmount.toInt().toString() else "")
    }
    var invoiceStatus by remember(seed) { mutableStateOf(seed.invoiceStatus) }
    var meetingAgenda by remember(seed) { mutableStateOf(seed.meetingAgenda) }
    var taskStatus by remember(seed) { mutableStateOf(seed.taskStatus) }

    val subtasks = remember(initial) {
        mutableStateListOf<SubtaskEntity>().apply {
            addAll(initial?.sortedSubtasks ?: emptyList())
        }
    }
    var newSubtaskTitle by remember { mutableStateOf("") }

    var showListMenu by remember { mutableStateOf(false) }
    var showRecurrenceMenu by remember { mutableStateOf(false) }
    var showAlertMenu by remember { mutableStateOf(false) }
    var showClientSection by remember {
        mutableStateOf(
            clientName.isNotBlank() || phone.isNotBlank() || email.isNotBlank() ||
                url.isNotBlank() || location.isNotBlank() || meetingAgenda.isNotBlank()
        )
    }
    var showInvoiceSection by remember {
        mutableStateOf(seed.invoiceStatus != InvoiceStatus.NONE || seed.invoiceAmount > 0)
    }

    val selectedList = lists.find { it.id == selectedListId }

    fun openDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = dueMillis
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                }
                dueMillis = updated.timeInMillis
                hasDate = true
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun openTimePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = dueMillis }
        TimePickerDialog(
            context,
            { _, hour, minute ->
                val updated = Calendar.getInstance().apply {
                    timeInMillis = dueMillis
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                dueMillis = updated.timeInMillis
                hasDate = true
                hasTime = true
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            false
        ).show()
    }

    fun buildEntity(): ReminderEntity = seed.copy(
        listId = selectedListId,
        title = title.trim(),
        notes = notes.trim(),
        dueAtMillis = if (hasDate) dueMillis else null,
        hasTime = hasDate && hasTime,
        priority = priority,
        isFlagged = isFlagged,
        recurrence = recurrence,
        earlyAlertMinutes = earlyAlertMin,
        clientName = clientName.trim(),
        phone = phone.trim(),
        email = email.trim(),
        url = url.trim(),
        location = location.trim(),
        tagsCsv = tagsText.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotEmpty() }.joinToString(","),
        estimatedMinutes = estimatedMinutes,
        invoiceAmount = invoiceAmountText.toDoubleOrNull() ?: 0.0,
        invoiceStatus = if (showInvoiceSection) {
            if (invoiceStatus == InvoiceStatus.NONE && (invoiceAmountText.toDoubleOrNull() ?: 0.0) > 0) {
                InvoiceStatus.DRAFT
            } else invoiceStatus
        } else InvoiceStatus.NONE,
        meetingAgenda = meetingAgenda.trim(),
        taskStatus = taskStatus,
        isCompleted = taskStatus == TaskStatus.DONE
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.background,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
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
        ) {
            // iOS Modal Navigation Header: Cancel | Title | Add/Done
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = c.blue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Text(
                    text = if (isEditing) "Details" else "New Reminder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.labelPrimary
                )
                val canSave = title.isNotBlank()
                Text(
                    text = if (isEditing) "Done" else "Add",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (canSave) c.blue else c.labelTertiary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = canSave) {
                            onSave(buildEntity(), subtasks.toList())
                            onDismiss()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Title & Notes Card
                IosGroupedCard {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        if (title.isEmpty()) {
                            Text(
                                text = "Title",
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                                color = c.labelTertiary
                            )
                        }
                        BasicTextField(
                            value = title,
                            onValueChange = { title = it },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = c.labelPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            cursorBrush = SolidColor(c.blue),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    IosHairline(startIndent = 16.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        if (notes.isEmpty()) {
                            Text(
                                text = "Notes, context, or meeting prep…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelTertiary
                            )
                        }
                        BasicTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = c.labelPrimary,
                                fontSize = 15.sp
                            ),
                            cursorBrush = SolidColor(c.blue),
                            minLines = 2,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Subtasks / Checklist Card
                IosGroupedCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Subtasks",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = c.labelPrimary
                        )
                        if (subtasks.isNotEmpty()) {
                            Text(
                                text = "${subtasks.count { it.isCompleted }}/${subtasks.size} done",
                                style = MaterialTheme.typography.labelMedium,
                                color = c.labelSecondary
                            )
                        }
                    }
                    subtasks.forEachIndexed { idx, sub ->
                        IosHairline(startIndent = 48.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IosCheckbox(
                                checked = sub.isCompleted,
                                accentColor = c.blue,
                                onToggle = {
                                    subtasks[idx] = sub.copy(isCompleted = !sub.isCompleted)
                                }
                            )
                            Text(
                                text = sub.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                                color = if (sub.isCompleted) c.labelSecondary else c.labelPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove",
                                tint = c.labelTertiary,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable { subtasks.removeAt(idx) }
                                    .padding(6.dp)
                            )
                        }
                    }
                    IosHairline(startIndent = 16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = c.blue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (newSubtaskTitle.isEmpty()) {
                                Text(
                                    text = "Add checklist step…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.labelTertiary
                                )
                            }
                            BasicTextField(
                                value = newSubtaskTitle,
                                onValueChange = { newSubtaskTitle = it },
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = c.labelPrimary),
                                cursorBrush = SolidColor(c.blue),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (newSubtaskTitle.isNotBlank()) {
                            Text(
                                text = "Add",
                                style = MaterialTheme.typography.labelLarge,
                                color = c.blue,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        subtasks.add(
                                            SubtaskEntity(
                                                reminderId = seed.id,
                                                title = newSubtaskTitle.trim(),
                                                sortOrder = subtasks.size
                                            )
                                        )
                                        newSubtaskTitle = ""
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Schedule Card: Date, Time, Quick Presets, Recurrence, Early Alert
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Date",
                        subtitle = if (hasDate) DateFormatters.formatDueLabel(dueMillis, false) else null,
                        leading = { IosIconBadge(Icons.Rounded.CalendarMonth, c.red, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = hasDate,
                                onCheckedChange = {
                                    hasDate = it
                                    if (!it) hasTime = false
                                }
                            )
                        },
                        onClick = { openDatePicker() }
                    )

                    AnimatedVisibility(visible = hasDate) {
                        Column {
                            // One-tap date chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(start = 56.dp, end = 14.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IosPillChip(
                                    text = "Today",
                                    color = c.blue,
                                    onClick = { dueMillis = DateFormatters.presetMillis(0, 14, 0) }
                                )
                                IosPillChip(
                                    text = "Tomorrow",
                                    color = c.orange,
                                    onClick = { dueMillis = DateFormatters.presetMillis(1, defaultAlertHour, defaultAlertMinute) }
                                )
                                IosPillChip(
                                    text = "Next Mon",
                                    color = c.indigo,
                                    onClick = { dueMillis = DateFormatters.nextMondayMillis(defaultAlertHour, defaultAlertMinute) }
                                )
                                IosPillChip(
                                    text = "Pick Date",
                                    color = c.slate,
                                    onClick = { openDatePicker() }
                                )
                            }
                            IosHairline()
                            IosGroupedRow(
                                title = "Time",
                                subtitle = if (hasTime) DateFormatters.formatTime(dueMillis) else null,
                                leading = { IosIconBadge(Icons.Rounded.Schedule, c.blue, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                                showChevron = false,
                                trailing = {
                                    IosSwitch(
                                        checked = hasTime,
                                        onCheckedChange = {
                                            hasTime = it
                                            if (it) openTimePicker()
                                        }
                                    )
                                },
                                onClick = { openTimePicker() }
                            )
                            IosHairline()
                            Box {
                                IosGroupedRow(
                                    title = "Repeat",
                                    leading = { IosIconBadge(Icons.Rounded.Repeat, c.teal, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                                    trailingText = recurrence.label,
                                    onClick = { showRecurrenceMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showRecurrenceMenu,
                                    onDismissRequest = { showRecurrenceMenu = false }
                                ) {
                                    Recurrence.entries.forEach { rec ->
                                        DropdownMenuItem(
                                            text = { Text(rec.label) },
                                            onClick = {
                                                recurrence = rec
                                                showRecurrenceMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            IosHairline()
                            Box {
                                IosGroupedRow(
                                    title = "Early Reminder",
                                    leading = { IosIconBadge(Icons.Rounded.NotificationsActive, c.purple, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                                    trailingText = EarlyAlert.fromMinutes(earlyAlertMin).label,
                                    onClick = { showAlertMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showAlertMenu,
                                    onDismissRequest = { showAlertMenu = false }
                                ) {
                                    EarlyAlert.entries.forEach { alert ->
                                        DropdownMenuItem(
                                            text = { Text(alert.label) },
                                            onClick = {
                                                earlyAlertMin = alert.minutes
                                                showAlertMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Priority & Flag & Duration & List Card
                IosGroupedCard {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            text = "Priority",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.labelSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        IosSegmentedControl(
                            items = TaskStatus.entries,
                            selectedItem = taskStatus,
                            labelProvider = {
                                when (it) {
                                    TaskStatus.BACKLOG -> "Backlog"
                                    TaskStatus.TODO -> "Todo"
                                    TaskStatus.IN_PROGRESS -> "Active"
                                    TaskStatus.DONE -> "Done"
                                }
                            },
                            onSelect = { taskStatus = it }
                        )
                        Spacer(Modifier.height(10.dp))
                        IosSegmentedControl(
                            items = Priority.entries,
                            selectedItem = priority,
                            labelProvider = {
                                when (it) {
                                    Priority.NONE -> "None"
                                    Priority.LOW -> "Low"
                                    Priority.MEDIUM -> "Med"
                                    Priority.HIGH -> "High"
                                    Priority.URGENT -> "Urgent"
                                }
                            },
                            onSelect = { priority = it }
                        )
                    }
                    IosHairline(startIndent = 16.dp)
                    IosGroupedRow(
                        title = "Flag",
                        leading = { IosIconBadge(Icons.Rounded.Flag, c.orange, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = isFlagged,
                                activeColor = c.orange,
                                onCheckedChange = { isFlagged = it }
                            )
                        }
                    )
                    IosHairline()
                    Box {
                        IosGroupedRow(
                            title = "List",
                            leading = {
                                IosIconBadge(
                                    icon = listIconVector(selectedList?.iconKey ?: "LIST"),
                                    color = c.accent(selectedList?.colorKey ?: "BLUE"),
                                    size = 30.dp,
                                    iconSize = 16.dp
                                )
                            },
                            trailingText = selectedList?.name ?: "Inbox",
                            onClick = { showListMenu = true }
                        )
                        DropdownMenu(
                            expanded = showListMenu,
                            onDismissRequest = { showListMenu = false }
                        ) {
                            lists.forEach { list ->
                                DropdownMenuItem(
                                    text = { Text(list.name) },
                                    onClick = {
                                        selectedListId = list.id
                                        showListMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IosHairline()
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IosIconBadge(Icons.Rounded.Alarm, c.indigo, size = 28.dp, iconSize = 16.dp, isCircle = false)
                            Text(
                                text = "Estimated Focus Time",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                color = c.labelPrimary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0 to "None", 5 to "5m", 15 to "15m", 30 to "30m", 45 to "45m", 60 to "1h", 120 to "2h")
                                .forEach { (mins, label) ->
                                    IosPillChip(
                                        text = label,
                                        color = if (estimatedMinutes == mins) c.indigo else c.slate,
                                        filled = estimatedMinutes == mins,
                                        onClick = { estimatedMinutes = mins }
                                    )
                                }
                        }
                    }
                }

                // Client / Contact / Link / Location Card (tailored for businesspeople & freelancers)
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Client, Contact & Link",
                        subtitle = if (!showClientSection) "Add phone, email, meeting URL, or tags" else null,
                        leading = { IosIconBadge(Icons.Rounded.Business, c.blue, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = showClientSection,
                                activeColor = c.blue,
                                onCheckedChange = { showClientSection = it }
                            )
                        }
                    )
                    AnimatedVisibility(visible = showClientSection) {
                        Column {
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Business, "Client / Company", clientName) { clientName = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Call, "Phone number (quick call)", phone) { phone = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Email, "Email address (quick mail)", email) { email = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Link, "Meeting or document URL", url) { url = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.LocationOn, "Location / context", location) { location = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Notes, "Meeting prep / talking points", meetingAgenda) { meetingAgenda = it }
                            IosHairline()
                            DetailInputRow(Icons.Rounded.Tag, "Tags (comma separated)", tagsText) { tagsText = it }
                        }
                    }
                }

                // Invoice & Cashflow Card
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Invoice & Billing",
                        subtitle = if (!showInvoiceSection) "Track amount & payment status" else null,
                        leading = { IosIconBadge(Icons.Rounded.ReceiptLong, c.green, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = showInvoiceSection,
                                activeColor = c.green,
                                onCheckedChange = {
                                    showInvoiceSection = it
                                    if (it && invoiceStatus == InvoiceStatus.NONE) {
                                        invoiceStatus = InvoiceStatus.DRAFT
                                    }
                                }
                            )
                        }
                    )
                    AnimatedVisibility(visible = showInvoiceSection) {
                        Column {
                            IosHairline()
                            DetailInputRow(
                                Icons.Rounded.ReceiptLong,
                                "Amount (\$)",
                                invoiceAmountText
                            ) { text -> invoiceAmountText = text.filter { ch -> ch.isDigit() || ch == '.' } }
                            IosHairline()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                InvoiceStatus.entries.filter { it != InvoiceStatus.NONE }.forEach { st ->
                                    val stColor = when (st) {
                                        InvoiceStatus.PAID -> c.green
                                        InvoiceStatus.OVERDUE -> c.red
                                        InvoiceStatus.SENT -> c.blue
                                        else -> c.slate
                                    }
                                    IosPillChip(
                                        text = st.label,
                                        color = stColor,
                                        filled = invoiceStatus == st,
                                        onClick = { invoiceStatus = st }
                                    )
                                }
                            }
                        }
                    }
                }

                // Focus Timer & Delete actions when editing
                if (isEditing) {
                    IosGroupedCard {
                        if (onStartFocus != null) {
                            IosGroupedRow(
                                title = "Start Focus Timer",
                                leading = { IosIconBadge(Icons.Rounded.Timer, c.purple, size = 30.dp, iconSize = 16.dp) },
                                onClick = {
                                    onDismiss()
                                    onStartFocus(buildEntity())
                                }
                            )
                        }
                        if (onDelete != null) {
                            if (onStartFocus != null) IosHairline()
                            IosGroupedRow(
                                title = "Delete Reminder",
                                leading = { IosIconBadge(Icons.Rounded.DeleteOutline, c.red, size = 30.dp, iconSize = 16.dp) },
                                destructive = true,
                                showChevron = false,
                                onClick = {
                                    onDelete(seed.id)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun DetailInputRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val c = RecallTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = c.labelSecondary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(Modifier.width(12.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.labelTertiary
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = c.labelPrimary,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(c.blue),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
