package com.recall.reminders.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ClientEntity
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.SmartListType
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.listIconVector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommandPaletteSheet(
    lists: List<ReminderListEntity>,
    reminders: List<ReminderWithSubtasks>,
    clients: List<ClientEntity>,
    onQuickCapture: () -> Unit,
    onOpenSmartList: (SmartListType) -> Unit,
    onOpenList: (ReminderListEntity) -> Unit,
    onOpenClients: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenReminder: (ReminderWithSubtasks) -> Unit,
    onDismiss: () -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val matchedLists = remember(query, lists) {
        if (query.isBlank()) lists.take(3)
        else lists.filter { it.name.contains(query, ignoreCase = true) }
    }
    val matchedReminders = remember(query, reminders) {
        if (query.isBlank()) reminders.filter { !it.reminder.isCompleted }.take(4)
        else reminders.filter {
            it.reminder.title.contains(query, ignoreCase = true) ||
                it.reminder.clientName.contains(query, ignoreCase = true) ||
                it.reminder.tagsCsv.contains(query, ignoreCase = true)
        }.take(6)
    }
    val matchedClients = remember(query, clients) {
        if (query.isBlank()) emptyList()
        else clients.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.company.contains(query, ignoreCase = true)
        }.take(3)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            // Command Search Input
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = c.surfaceSecondary,
                border = BorderStroke(1.dp, c.borderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = c.indigo,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Jump to page, task, client, or command…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelTertiary
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            cursorBrush = SolidColor(c.indigo),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.labelPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    Text(
                        text = "⌘K",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = c.labelTertiary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (query.isBlank()) {
                    item {
                        CommandSectionLabel("COMMANDS")
                    }
                    item {
                        CommandRow("New Task (Quick Capture)", "⌘N", Icons.Rounded.Add, c.indigo) {
                            onDismiss()
                            onQuickCapture()
                        }
                    }
                    item {
                        CommandRow("Go to Today", "G T", Icons.Rounded.Today, c.blue) {
                            onDismiss()
                            onOpenSmartList(SmartListType.TODAY)
                        }
                    }
                    item {
                        CommandRow("Go to Clients & Cashflow", "G C", Icons.Rounded.Business, c.green) {
                            onDismiss()
                            onOpenClients()
                        }
                    }
                    item {
                        CommandRow("Browse Executive Templates", "T", Icons.Rounded.AutoAwesome, c.purple) {
                            onDismiss()
                            onOpenTemplates()
                        }
                    }
                }

                if (matchedLists.isNotEmpty()) {
                    item { CommandSectionLabel("PAGES") }
                    items(matchedLists, key = { "list_${it.id}" }) { list ->
                        CommandRow(
                            title = list.name,
                            shortcut = "Page",
                            icon = listIconVector(list.iconKey),
                            tint = c.accent(list.colorKey)
                        ) {
                            onDismiss()
                            onOpenList(list)
                        }
                    }
                }

                if (matchedClients.isNotEmpty()) {
                    item { CommandSectionLabel("CLIENTS") }
                    items(matchedClients, key = { "client_${it.id}" }) { client ->
                        CommandRow(
                            title = if (client.company.isNotBlank()) "${client.name} · ${client.company}" else client.name,
                            shortcut = "CRM",
                            icon = Icons.Rounded.Business,
                            tint = c.green
                        ) {
                            onDismiss()
                            onOpenClients()
                        }
                    }
                }

                if (matchedReminders.isNotEmpty()) {
                    item { CommandSectionLabel("TASKS") }
                    items(matchedReminders, key = { "rem_${it.reminder.id}" }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onDismiss()
                                    onOpenReminder(item)
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearStatusIcon(
                                status = item.reminder.taskStatus,
                                isCompleted = item.reminder.isCompleted,
                                accentColor = c.indigo,
                                onToggle = {}
                            )
                            Text(
                                text = item.reminder.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (item.reminder.clientName.isNotBlank()) {
                                Text(
                                    text = item.reminder.clientName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.labelTertiary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun CommandSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        ),
        color = RecallTheme.colors.labelTertiary,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Composable
private fun CommandRow(
    title: String,
    shortcut: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val c = RecallTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = c.labelPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(c.surfaceSecondary)
                .border(1.dp, c.borderSubtle, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = shortcut,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = c.labelTertiary
            )
        }
    }
}
