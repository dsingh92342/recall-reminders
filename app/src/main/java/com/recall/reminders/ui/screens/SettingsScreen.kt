package com.recall.reminders.ui.screens

import android.app.TimePickerDialog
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WbSunny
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ThemeMode
import com.recall.reminders.data.UserSettings
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosGroupedRow
import com.recall.reminders.ui.components.IosHairline
import com.recall.reminders.ui.components.IosIconBadge
import com.recall.reminders.ui.components.IosSectionHeader
import com.recall.reminders.ui.components.IosSegmentedControl
import com.recall.reminders.ui.components.IosSwitch
import com.recall.reminders.ui.theme.RecallTheme

@Composable
fun SettingsScreen(
    settings: UserSettings,
    notificationsGranted: Boolean,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onRequestNotifications: () -> Unit,
    onExportJson: () -> Unit,
    onLoadSampleData: () -> Unit,
    onClearCompleted: () -> Unit
) {
    val c = RecallTheme.colors
    val context = LocalContext.current
    var nameDraft by remember(settings.userName) { mutableStateOf(settings.userName) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 4.dp,
            bottom = contentPadding.calculateBottomPadding() + 40.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Row(
                    modifier = Modifier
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
                        text = "Back",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = c.blue
                    )
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.displayLarge,
                    color = c.labelPrimary,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }

        // Notification permission banner if missing
        if (!notificationsGranted) {
            item {
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Enable Notifications",
                        subtitle = "Required so due-time alerts & snooze actions appear",
                        leading = { IosIconBadge(Icons.Rounded.NotificationsActive, c.red, size = 32.dp, iconSize = 18.dp, isCircle = false) },
                        onClick = onRequestNotifications
                    )
                }
            }
        }

        // Profile & Greeting
        item {
            Column {
                IosSectionHeader(text = "Profile")
                IosGroupedCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IosIconBadge(Icons.Rounded.Person, c.blue, size = 30.dp, iconSize = 17.dp, isCircle = false)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Greeting Name",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                            color = c.labelPrimary
                        )
                        Spacer(Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            BasicTextField(
                                value = nameDraft,
                                onValueChange = {
                                    nameDraft = it
                                    onUpdateSettings { s -> s.copy(userName = it.trim()) }
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = c.blue,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(c.blue),
                                singleLine = true
                            )
                        }
                    }
                    IosHairline()
                    IosGroupedRow(
                        title = "Show Morning Brief Card",
                        leading = { IosIconBadge(Icons.Rounded.AutoAwesome, c.indigo, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = settings.showMorningBriefCard,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(showMorningBriefCard = v) } }
                            )
                        }
                    )
                }
            }
        }

        // Appearance
        item {
            Column {
                IosSectionHeader(text = "Appearance")
                IosGroupedCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            IosIconBadge(Icons.Rounded.Palette, c.purple, size = 30.dp, iconSize = 16.dp, isCircle = false)
                            Text(
                                text = "Theme",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                                color = c.labelPrimary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        IosSegmentedControl(
                            items = ThemeMode.entries,
                            selectedItem = settings.themeMode,
                            labelProvider = { it.label },
                            onSelect = { mode -> onUpdateSettings { it.copy(themeMode = mode) } }
                        )
                    }
                }
            }
        }

        // Schedule & Morning Digest
        item {
            Column {
                IosSectionHeader(text = "Executive Schedule")
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Daily Morning Brief Alert",
                        subtitle = "Summary notification of today's tasks & overdue items",
                        leading = { IosIconBadge(Icons.Rounded.WbSunny, c.orange, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = settings.morningBriefEnabled,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(morningBriefEnabled = v) } }
                            )
                        }
                    )
                    if (settings.morningBriefEnabled) {
                        IosHairline()
                        IosGroupedRow(
                            title = "Brief Time",
                            leading = { IosIconBadge(Icons.Rounded.Schedule, c.orange, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                            trailingText = DateFormatters.formatHourMinute(settings.morningBriefHour, settings.morningBriefMinute),
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m ->
                                        onUpdateSettings { it.copy(morningBriefHour = h, morningBriefMinute = m) }
                                    },
                                    settings.morningBriefHour,
                                    settings.morningBriefMinute,
                                    false
                                ).show()
                            }
                        )
                    }
                    IosHairline()
                    IosGroupedRow(
                        title = "Default Reminder Time",
                        leading = { IosIconBadge(Icons.Rounded.Schedule, c.blue, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        trailingText = DateFormatters.formatHourMinute(settings.defaultAlertHour, settings.defaultAlertMinute),
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    onUpdateSettings { it.copy(defaultAlertHour = h, defaultAlertMinute = m) }
                                },
                                settings.defaultAlertHour,
                                settings.defaultAlertMinute,
                                false
                            ).show()
                        }
                    )
                }
            }
        }

        // Interaction
        item {
            Column {
                IosSectionHeader(text = "Preferences")
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Haptic Feedback",
                        leading = { IosIconBadge(Icons.Rounded.TouchApp, c.teal, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = settings.hapticsEnabled,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(hapticsEnabled = v) } }
                            )
                        }
                    )
                    IosHairline()
                    IosGroupedRow(
                        title = "Confirm Before Deleting",
                        leading = { IosIconBadge(Icons.Rounded.Shield, c.green, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = settings.confirmDelete,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(confirmDelete = v) } }
                            )
                        }
                    )
                }
            }
        }

        // Data Management
        item {
            Column {
                IosSectionHeader(text = "Data & Backup")
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Export Backup (JSON)",
                        subtitle = "Share or archive all lists, reminders & subtasks",
                        leading = { IosIconBadge(Icons.Rounded.FileDownload, c.blue, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                        onClick = onExportJson
                    )
                    IosHairline()
                    IosGroupedRow(
                        title = "Add Sample Executive Tasks",
                        subtitle = "Populate realistic client & invoice reminders",
                        leading = { IosIconBadge(Icons.Rounded.AutoAwesome, c.purple, size = 30.dp, iconSize = 16.dp, isCircle = false) },
                        onClick = onLoadSampleData
                    )
                    IosHairline()
                    IosGroupedRow(
                        title = "Clear All Completed",
                        leading = { IosIconBadge(Icons.Rounded.DeleteSweep, c.red, size = 30.dp, iconSize = 17.dp, isCircle = false) },
                        destructive = true,
                        showChevron = false,
                        onClick = onClearCompleted
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Recall · Executive Reminders v1.0",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = c.labelSecondary
                )
                Text(
                    text = "Designed for clarity, speed & focus · 100% private offline storage",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.labelTertiary
                )
            }
        }
    }
}
