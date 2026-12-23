package com.recall.reminders.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ClientEntity
import com.recall.reminders.data.InvoiceStatus
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosPillChip
import com.recall.reminders.ui.components.IosSegmentedControl
import com.recall.reminders.ui.components.IosSwitch
import com.recall.reminders.ui.components.QuickActionType
import com.recall.reminders.ui.theme.RecallTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ClientsScreen(
    clients: List<ClientEntity>,
    reminders: List<ReminderWithSubtasks>,
    contentPadding: PaddingValues,
    onSaveClient: (ClientEntity) -> Unit,
    onDeleteClient: (ClientEntity) -> Unit,
    onQuickAction: (QuickActionType, String) -> Unit,
    onNewReminderForClient: (ClientEntity) -> Unit,
    onCycleInvoiceStatus: (Long) -> Unit,
    onOpenReminder: (ReminderWithSubtasks) -> Unit
) {
    val c = RecallTheme.colors
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Clients, 1 = Invoices
    var vipOnly by remember { mutableStateOf(false) }
    var editingClient by remember { mutableStateOf<ClientEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }

    val invoiceItems = remember(reminders) {
        reminders.filter { it.reminder.invoiceStatus != InvoiceStatus.NONE }
            .sortedBy { it.reminder.invoiceStatus == InvoiceStatus.PAID }
    }
    val pendingTotal = remember(invoiceItems) {
        invoiceItems.filter { it.reminder.invoiceStatus != InvoiceStatus.PAID }
            .sumOf { it.reminder.invoiceAmount }
    }
    val paidTotal = remember(invoiceItems) {
        invoiceItems.filter { it.reminder.invoiceStatus == InvoiceStatus.PAID }
            .sumOf { it.reminder.invoiceAmount }
    }
    val totalRetainer = remember(clients) { clients.sumOf { it.retainerAmount } }

    val visibleClients = remember(clients, vipOnly) {
        if (vipOnly) clients.filter { it.isVip } else clients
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "EXECUTIVE CRM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = c.gold
                    )
                    Text(
                        text = "Clients & Cashflow",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp),
                        color = c.labelPrimary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(c.gold)
                        .clickable {
                            editingClient = null
                            showEditor = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Client",
                        tint = Color(0xFF11131A),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // KPI Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = c.surface,
                border = BorderStroke(1.dp, c.borderSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CrmMetric("Retainers/mo", formatMoney(totalRetainer), c.gold)
                    CrmMetric("Pending Inv.", formatMoney(pendingTotal), c.orange)
                    CrmMetric("Collected", formatMoney(paidTotal), c.green)
                }
            }
        }

        item {
            IosSegmentedControl(
                items = listOf(0, 1),
                selectedItem = selectedTab,
                labelProvider = { if (it == 0) "Clients (${clients.size})" else "Invoices (${invoiceItems.size})" },
                onSelect = { selectedTab = it }
            )
        }

        if (selectedTab == 0) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChipButton("All Clients", !vipOnly) { vipOnly = false }
                    FilterChipButton("VIP Only", vipOnly) { vipOnly = true }
                }
            }

            if (visibleClients.isEmpty()) {
                item {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = c.labelTertiary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No clients yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.labelPrimary
                            )
                            Text(
                                text = "Tap + to add a founder, client, or key partner.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelSecondary
                            )
                        }
                    }
                }
            } else {
                items(visibleClients, key = { it.id }) { client ->
                    val openTasksCount = remember(reminders, client.name, client.company) {
                        reminders.count {
                            !it.reminder.isCompleted &&
                                (it.reminder.clientName.contains(client.name, ignoreCase = true) ||
                                    (client.company.isNotBlank() && it.reminder.clientName.contains(client.company, ignoreCase = true)))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = c.surface,
                        border = BorderStroke(1.dp, if (client.isVip) c.gold.copy(alpha = 0.4f) else c.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingClient = client
                                showEditor = true
                            }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (client.isVip) c.gold.copy(alpha = 0.18f) else c.indigo.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = client.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (client.isVip) c.gold else c.indigo
                                        )
                                    }
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = client.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = c.labelPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (client.isVip) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = "VIP",
                                                    tint = c.gold,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                        val sub = listOf(client.role, client.company)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                text = sub,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = c.labelSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (client.retainerAmount > 0) {
                                    IosPillChip(
                                        text = "${formatMoney(client.retainerAmount)}/mo",
                                        color = c.green
                                    )
                                }
                            }

                            if (client.notes.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = client.notes,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = c.labelSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (client.phone.isNotBlank()) {
                                    ActionPill("Call", Icons.Rounded.Call, c.green) {
                                        onQuickAction(QuickActionType.CALL, client.phone)
                                    }
                                }
                                if (client.email.isNotBlank()) {
                                    ActionPill("Email", Icons.Rounded.Email, c.blue) {
                                        onQuickAction(QuickActionType.EMAIL, client.email)
                                    }
                                }
                                ActionPill("+ Task", Icons.Rounded.Add, c.gold) {
                                    onNewReminderForClient(client)
                                }
                                Spacer(Modifier.weight(1f))
                                if (openTasksCount > 0) {
                                    Text(
                                        text = "$openTasksCount open",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.labelTertiary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Invoices & Cashflow Tab
            if (invoiceItems.isEmpty()) {
                item {
                    IosGroupedCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = c.labelTertiary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "No tracked invoices",
                                style = MaterialTheme.typography.titleMedium,
                                color = c.labelPrimary
                            )
                            Text(
                                text = "Add an invoice amount & status inside any reminder.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = c.labelSecondary
                            )
                        }
                    }
                }
            } else {
                items(invoiceItems, key = { it.reminder.id }) { item ->
                    val r = item.reminder
                    val statusColor = when (r.invoiceStatus) {
                        InvoiceStatus.PAID -> c.green
                        InvoiceStatus.OVERDUE -> c.red
                        InvoiceStatus.SENT -> c.blue
                        InvoiceStatus.DRAFT -> c.slate
                        InvoiceStatus.NONE -> c.labelTertiary
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = c.surface,
                        border = BorderStroke(1.dp, c.borderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReminder(item) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = r.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.labelPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val meta = listOfNotNull(
                                    r.clientName.takeIf { it.isNotBlank() },
                                    r.effectiveDueMillis?.let { DateFormatters.formatDueLabel(it, r.hasTime) }
                                ).joinToString(" · ")
                                if (meta.isNotBlank()) {
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = c.labelSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatMoney(r.invoiceAmount),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = c.labelPrimary
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(statusColor.copy(alpha = 0.16f))
                                        .clickable { onCycleInvoiceStatus(r.id) }
                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (r.invoiceStatus == InvoiceStatus.PAID) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = statusColor,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Text(
                                            text = r.invoiceStatus.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = statusColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        ClientEditorSheet(
            initial = editingClient,
            onDismiss = { showEditor = false },
            onSave = {
                onSaveClient(it)
                showEditor = false
            },
            onDelete = {
                onDeleteClient(it)
                showEditor = false
            }
        )
    }
}

@Composable
private fun CrmMetric(label: String, value: String, color: Color) {
    val c = RecallTheme.colors
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = c.labelSecondary
        )
    }
}

@Composable
private fun FilterChipButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = RecallTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) c.gold else c.surface)
            .border(1.dp, if (selected) c.gold else c.borderSubtle, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color(0xFF11131A) else c.labelSecondary
        )
    }
}

@Composable
private fun ActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(13.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ClientEditorSheet(
    initial: ClientEntity?,
    onDismiss: () -> Unit,
    onSave: (ClientEntity) -> Unit,
    onDelete: (ClientEntity) -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var company by remember { mutableStateOf(initial?.company ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var retainer by remember { mutableStateOf(if ((initial?.retainerAmount ?: 0.0) > 0) initial!!.retainerAmount.toInt().toString() else "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var isVip by remember { mutableStateOf(initial?.isVip ?: false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initial == null) "New Client" else "Edit Client",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = c.labelPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (initial != null) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(c.red.copy(alpha = 0.14f))
                                .clickable { onDelete(initial) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = c.red, modifier = Modifier.size(18.dp))
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(c.surfaceTertiary)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.labelSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }

            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Client Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = retainer, onValueChange = { retainer = it.filter { ch -> ch.isDigit() || ch == '.' } }, label = { Text("Monthly Retainer (\$)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Executive Notes / Preferences") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mark as VIP Partner", style = MaterialTheme.typography.bodyLarge, color = c.labelPrimary)
                IosSwitch(checked = isVip, onCheckedChange = { isVip = it })
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (name.isNotBlank()) c.gold else c.surfaceTertiary)
                    .clickable(enabled = name.isNotBlank()) {
                        onSave(
                            (initial ?: ClientEntity(name = name)).copy(
                                name = name.trim(),
                                company = company.trim(),
                                role = role.trim(),
                                phone = phone.trim(),
                                email = email.trim(),
                                retainerAmount = retainer.toDoubleOrNull() ?: 0.0,
                                notes = notes.trim(),
                                isVip = isVip
                            )
                        )
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Save Client",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (name.isNotBlank()) Color(0xFF11131A) else c.labelTertiary
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun formatMoney(amount: Double): String {
    val fmt = NumberFormat.getCurrencyInstance(Locale.US)
    fmt.maximumFractionDigits = 0
    return fmt.format(amount)
}
