package com.recall.reminders.ui.components

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.Priority
import com.recall.reminders.data.Recurrence
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.domain.NaturalLanguageParser
import com.recall.reminders.domain.ParsedQuickInput
import com.recall.reminders.ui.theme.RecallTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickCaptureSheet(
    lists: List<ReminderListEntity>,
    activeListId: Long?,
    defaultHour: Int,
    defaultMinute: Int,
    initialText: String = "",
    onDismiss: () -> Unit,
    onQuickAdd: (ParsedQuickInput) -> Unit,
    onExpandFullEditor: (ParsedQuickInput) -> Unit
) {
    val c = RecallTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var input by remember(initialText) { mutableStateOf(initialText) }
    val focusRequester = remember { FocusRequester() }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                input = if (input.isBlank()) spoken else "$input $spoken"
            }
        }
    }

    val parsed = remember(input, lists) {
        NaturalLanguageParser.parse(input, lists, defaultHour, defaultMinute)
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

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
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = c.blue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Quick Capture",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = c.labelPrimary
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(c.gold.copy(alpha = 0.16f))
                            .clickable {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                    )
                                    putExtra(
                                        RecognizerIntent.EXTRA_PROMPT,
                                        "Speak reminder (e.g. Call Aarav tomorrow 3pm !high)"
                                    )
                                }
                                runCatching { voiceLauncher.launch(intent) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = "Voice to Reminder",
                            tint = c.gold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(c.surfaceTertiary)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = c.labelSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            IosGroupedCard(cornerRadius = 16.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    if (input.isEmpty()) {
                        Text(
                            text = "e.g. \"Send invoice tomorrow 5pm #Clients !high\"",
                            style = MaterialTheme.typography.bodyLarge,
                            color = c.labelTertiary
                        )
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = c.labelPrimary,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(c.blue),
                        maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (input.isNotBlank()) {
                                    onQuickAdd(parsed.copy(matchedListId = parsed.matchedListId ?: activeListId))
                                    onDismiss()
                                }
                            }
                        )
                    )
                }
            }

            // Live NLP preview chips
            val hasParsedTokens = parsed.dueAtMillis != null || parsed.priority != Priority.NONE ||
                parsed.recurrence != Recurrence.NONE || parsed.matchedListName != null ||
                parsed.tags.isNotEmpty() || parsed.isFlagged || parsed.estimatedMinutes > 0

            AnimatedVisibility(visible = hasParsedTokens) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    parsed.dueAtMillis?.let { due ->
                        IosPillChip(
                            text = DateFormatters.formatDueLabel(due, parsed.hasTime),
                            color = c.blue,
                            icon = Icons.Rounded.Schedule
                        )
                    }
                    if (parsed.recurrence != Recurrence.NONE) {
                        IosPillChip(
                            text = parsed.recurrence.label,
                            color = c.teal,
                            icon = Icons.Rounded.Repeat
                        )
                    }
                    if (parsed.priority != Priority.NONE) {
                        IosPillChip(
                            text = parsed.priority.label,
                            color = c.priorityColor(parsed.priority),
                            filled = parsed.priority == Priority.URGENT
                        )
                    }
                    if (parsed.isFlagged) {
                        IosPillChip(
                            text = "Flagged",
                            color = c.orange,
                            icon = Icons.Rounded.Flag
                        )
                    }
                    parsed.matchedListName?.let { listName ->
                        IosPillChip(
                            text = listName,
                            color = c.indigo
                        )
                    }
                    if (parsed.estimatedMinutes > 0) {
                        IosPillChip(
                            text = DateFormatters.formatDuration(parsed.estimatedMinutes),
                            color = c.purple
                        )
                    }
                    parsed.tags.forEach { tag ->
                        IosPillChip(text = "#$tag", color = c.slate)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick syntax helper chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val snippets = listOf(
                    "today 5pm", "tomorrow 9am", "friday", "every week",
                    "!urgent", "!high", "#Clients", "#Invoices", "for 30m"
                )
                snippets.forEach { token ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surface)
                            .clickable {
                                input = if (input.isBlank()) token else "${input.trimEnd()} $token "
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = token,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = c.labelSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(c.surface)
                        .clickable {
                            onExpandFullEditor(parsed.copy(matchedListId = parsed.matchedListId ?: activeListId))
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = c.blue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Full details",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.blue
                    )
                }

                val canSend = input.isNotBlank()
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (canSend) c.blue else c.surfaceTertiary)
                        .clickable(enabled = canSend) {
                            onQuickAdd(parsed.copy(matchedListId = parsed.matchedListId ?: activeListId))
                            onDismiss()
                        }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Add Reminder",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (canSend) Color.White else c.labelTertiary
                    )
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = if (canSend) Color.White else c.labelTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
