package com.recall.reminders.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.IosColorKey
import com.recall.reminders.data.ListIconKey
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.toVector

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListEditorSheet(
    existing: ReminderListEntity? = null,
    onDismiss: () -> Unit,
    onSave: (ReminderListEntity) -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var colorKey by remember(existing) { mutableStateOf(IosColorKey.fromKey(existing?.colorKey ?: "BLUE")) }
    var iconKey by remember(existing) { mutableStateOf(ListIconKey.fromKey(existing?.iconKey ?: "LIST")) }
    var isPinned by remember(existing) { mutableStateOf(existing?.isPinned ?: false) }

    val previewColor = c.accent(colorKey)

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
                    text = if (existing == null) "New List" else "Edit List",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.labelPrimary
                )
                val canSave = name.isNotBlank()
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (canSave) c.blue else c.labelTertiary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = canSave) {
                            onSave(
                                (existing ?: ReminderListEntity(name = "")).copy(
                                    name = name.trim(),
                                    colorKey = colorKey.name,
                                    iconKey = iconKey.name,
                                    isPinned = isPinned
                                )
                            )
                            onDismiss()
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live badge preview & centered name field (just like Apple Reminders!)
                IosGroupedCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .shadow(12.dp, CircleShape, ambientColor = previewColor, spotColor = previewColor)
                                .clip(CircleShape)
                                .background(previewColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconKey.toVector(),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surfaceSecondary)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (name.isEmpty()) {
                                Text(
                                    text = "List Name",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = c.labelTertiary,
                                    textAlign = TextAlign.Center
                                )
                            }
                            BasicTextField(
                                value = name,
                                onValueChange = { name = it },
                                textStyle = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = previewColor,
                                    textAlign = TextAlign.Center,
                                    fontSize = 20.sp
                                ),
                                cursorBrush = SolidColor(previewColor),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Pin toggle
                IosGroupedCard {
                    IosGroupedRow(
                        title = "Pin to top of Home",
                        leading = { IosIconBadge(Icons.Rounded.PushPin, c.orange, size = 30.dp, iconSize = 16.dp) },
                        showChevron = false,
                        trailing = {
                            IosSwitch(
                                checked = isPinned,
                                activeColor = c.orange,
                                onCheckedChange = { isPinned = it }
                            )
                        }
                    )
                }

                // Color grid
                IosGroupedCard {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        maxItemsInEachRow = 5
                    ) {
                        IosColorKey.entries.forEach { ck ->
                            val selected = ck == colorKey
                            val swatch = c.accent(ck)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .then(
                                        if (selected) Modifier.border(3.dp, c.labelTertiary.copy(alpha = 0.6f), CircleShape)
                                        else Modifier
                                    )
                                    .padding(if (selected) 4.dp else 0.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .clickable { colorKey = ck }
                            )
                        }
                    }
                }

                // Icon grid
                IosGroupedCard {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ListIconKey.entries.forEach { ik ->
                            val selected = ik == iconKey
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) previewColor.copy(alpha = 0.16f) else c.surfaceSecondary)
                                    .then(
                                        if (selected) Modifier.border(2.dp, previewColor, CircleShape)
                                        else Modifier
                                    )
                                    .clickable { iconKey = ik },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = ik.toVector(),
                                    contentDescription = ik.label,
                                    tint = if (selected) previewColor else c.labelSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
            }
        }
    }
}
