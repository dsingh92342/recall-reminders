package com.recall.reminders.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SubdirectoryArrowRight
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.InvoiceStatus
import com.recall.reminders.data.Priority
import com.recall.reminders.data.Recurrence
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.ReminderWithSubtasks
import com.recall.reminders.data.TaskStatus
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.domain.UrgencyScorer
import com.recall.reminders.ui.theme.RecallTheme
import kotlin.math.roundToInt

@Composable
fun IosGroupedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val c = RecallTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = c.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, c.borderSubtle)
    ) {
        Column(content = content)
    }
}

@Composable
fun IosHairline(startIndent: Dp = 54.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.5.dp,
        color = RecallTheme.colors.separator.copy(alpha = 0.65f)
    )
}

@Composable
fun IosIconBadge(
    icon: ImageVector,
    color: Color,
    size: Dp = 32.dp,
    iconSize: Dp = 18.dp,
    isCircle: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(if (isCircle) CircleShape else RoundedCornerShape(8.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun IosGroupedRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailingText: String? = null,
    trailingTextColor: Color? = null,
    showChevron: Boolean = true,
    destructive: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val c = RecallTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "row_spring"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = androidx.compose.foundation.LocalIndication.current,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                ),
                color = if (destructive) c.red else c.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = c.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        } else if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = trailingTextColor ?: c.labelSecondary
            )
        }
        if (showChevron) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = c.labelTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = RecallTheme.colors.green
) {
    val c = RecallTheme.colors
    val haptic = LocalHapticFeedback.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor else c.surfaceTertiary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ios_switch_track"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "ios_switch_thumb"
    )

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCheckedChange(!checked)
            }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun <T> IosSegmentedControl(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = RecallTheme.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(c.surfaceTertiary.copy(alpha = if (c.isDark) 0.7f else 0.85f))
            .padding(2.5.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEach { item ->
            val selected = item == selectedItem
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .then(
                        if (selected) {
                            Modifier
                                .shadow(if (c.isDark) 0.dp else 2.dp, RoundedCornerShape(8.dp))
                                .background(
                                    if (c.isDark) Color(0xFF636366) else Color.White,
                                    RoundedCornerShape(8.dp)
                                )
                        } else {
                            Modifier
                        }
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(item)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 12.5.sp
                    ),
                    color = if (selected) c.labelPrimary else c.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LinearStatusIcon(
    status: TaskStatus,
    isCompleted: Boolean,
    accentColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = RecallTheme.colors
    val haptic = LocalHapticFeedback.current
    val effectiveStatus = if (isCompleted) TaskStatus.DONE else status

    Box(
        modifier = modifier
            .size(32.dp)
            .clip(CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            },
        contentAlignment = Alignment.Center
    ) {
        when (effectiveStatus) {
            TaskStatus.DONE -> {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(c.blue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            TaskStatus.IN_PROGRESS -> {
                Canvas(modifier = Modifier.size(19.dp)) {
                    drawCircle(
                        color = c.orange,
                        style = Stroke(width = 1.8.dp.toPx())
                    )
                    drawArc(
                        color = c.orange,
                        startAngle = -90f,
                        sweepAngle = 180f,
                        useCenter = true
                    )
                }
            }
            TaskStatus.BACKLOG -> {
                Canvas(modifier = Modifier.size(19.dp)) {
                    drawCircle(
                        color = c.labelTertiary,
                        style = Stroke(
                            width = 1.7.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f),
                            cap = StrokeCap.Round
                        )
                    )
                }
            }
            TaskStatus.TODO -> {
                Canvas(modifier = Modifier.size(19.dp)) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.85f),
                        style = Stroke(width = 1.7.dp.toPx())
                    )
                }
            }
        }
    }
}

@Composable
fun IosCheckbox(
    checked: Boolean,
    accentColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = RecallTheme.colors
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.0f else 1.0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "checkbox_scale"
    )
    val fillColor by animateColorAsState(
        targetValue = if (checked) accentColor else Color.Transparent,
        label = "checkbox_fill"
    )
    val ringColor by animateColorAsState(
        targetValue = if (checked) accentColor else accentColor.copy(alpha = 0.72f),
        label = "checkbox_ring"
    )

    Box(
        modifier = modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggle()
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(fillColor)
                .border(
                    width = 1.9.dp,
                    color = if (checked) accentColor else ringColor.takeIf { it != Color.Transparent } ?: c.labelTertiary,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Completed",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun IosPillChip(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    filled: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val bg = if (filled) color else color.copy(alpha = 0.13f)
    val fg = if (filled) Color.White else color
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            ),
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun IosSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    trailingColor: Color? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    val c = RecallTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                letterSpacing = (-0.2).sp
            ),
            color = c.labelPrimary
        )
        if (!trailing.isNullOrBlank()) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = trailingColor ?: c.blue,
                modifier = if (onTrailingClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onTrailingClick)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                } else Modifier
            )
        }
    }
}

@Composable
fun SwipeableReminderRow(
    item: ReminderWithSubtasks,
    list: ReminderListEntity?,
    showListTag: Boolean,
    onToggleComplete: () -> Unit,
    onOpenDetail: () -> Unit,
    onToggleFlag: () -> Unit,
    onSnooze: () -> Unit,
    onDelete: () -> Unit,
    onFocus: () -> Unit,
    onQuickAction: (QuickActionType, String) -> Unit
) {
    val c = RecallTheme.colors
    val r = item.reminder
    val density = LocalDensity.current
    val maxSwipePx = with(density) { 198.dp.toPx() }
    var offsetX by remember(r.id) { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium),
        label = "swipe_offset"
    )

    val ringColor = when {
        r.priority == Priority.URGENT -> c.red
        r.priority == Priority.HIGH -> c.orange
        list != null -> c.accent(list.colorKey)
        else -> c.blue
    }
    val overdue = DateFormatters.isOverdue(r.effectiveDueMillis, r.hasTime, r.isCompleted)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.surface)
    ) {
        // Revealed iOS swipe action buttons on right
        if (animatedOffset < -2f) {
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(c.surfaceTertiary),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SwipeActionButton(
                    icon = Icons.Rounded.Alarm,
                    label = "Snooze",
                    color = c.indigo,
                    onClick = {
                        offsetX = 0f
                        onSnooze()
                    }
                )
                SwipeActionButton(
                    icon = Icons.Rounded.Flag,
                    label = if (r.isFlagged) "Unflag" else "Flag",
                    color = c.orange,
                    onClick = {
                        offsetX = 0f
                        onToggleFlag()
                    }
                )
                SwipeActionButton(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Delete",
                    color = c.red,
                    onClick = {
                        offsetX = 0f
                        onDelete()
                    }
                )
            }
        }

        // Foreground Row
        Row(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .fillMaxWidth()
                .background(c.surface)
                .pointerInput(r.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            offsetX = if (offsetX < -maxSwipePx * 0.35f) -maxSwipePx else 0f
                        },
                        onDragCancel = { offsetX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            offsetX = (offsetX + dragAmount).coerceIn(-maxSwipePx, 0f)
                        }
                    )
                }
                .clickable {
                    if (offsetX < -10f) {
                        offsetX = 0f
                    } else {
                        onOpenDetail()
                    }
                }
                .padding(start = 8.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.Top
        ) {
            LinearStatusIcon(
                status = r.taskStatus,
                isCompleted = r.isCompleted,
                accentColor = ringColor,
                onToggle = onToggleComplete,
                modifier = Modifier.padding(top = 0.dp)
            )
            Spacer(Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                // Title row with priority prefix
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (r.priority != Priority.NONE && !r.isCompleted) {
                        if (r.priority == Priority.URGENT) {
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(c.red)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "URGENT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = Color.White
                                )
                            }
                        } else {
                            Text(
                                text = r.priority.badge,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = c.priorityColor(r.priority),
                                modifier = Modifier.padding(end = 5.dp)
                            )
                        }
                    }
                    Text(
                        text = r.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            textDecoration = if (r.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = if (r.isCompleted) c.labelSecondary else c.labelPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (r.isFlagged) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.Flag,
                            contentDescription = "Flagged",
                            tint = c.orange,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Client / Notes preview
                if (r.clientName.isNotBlank() || r.notes.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    val preview = buildString {
                        if (r.clientName.isNotBlank()) append(r.clientName)
                        if (r.clientName.isNotBlank() && r.notes.isNotBlank()) append(" — ")
                        if (r.notes.isNotBlank()) append(r.notes)
                    }
                    Text(
                        text = preview,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = c.labelSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Meta line: due date, recurrence, subtasks, location, duration, invoice, urgency, list dot
                val due = r.effectiveDueMillis
                val urgency = if (!r.isCompleted) UrgencyScorer.assess(r) else null
                val hasMeta = due != null || r.recurrence != Recurrence.NONE ||
                    item.subtasks.isNotEmpty() || r.estimatedMinutes > 0 ||
                    r.location.isNotBlank() || r.invoiceStatus != InvoiceStatus.NONE ||
                    (urgency != null && urgency.score >= 65) || (showListTag && list != null)

                if (hasMeta) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (due != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = if (overdue) c.red else c.labelSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = DateFormatters.formatDueLabel(due, r.hasTime),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (overdue) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = if (overdue) c.red else c.labelSecondary
                                )
                            }
                        }

                        if (r.recurrence != Recurrence.NONE) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = null,
                                    tint = c.blue,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = r.recurrence.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.blue
                                )
                            }
                        }

                        if (item.subtasks.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SubdirectoryArrowRight,
                                    contentDescription = null,
                                    tint = c.labelSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${item.completedSubtaskCount}/${item.subtasks.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = c.labelSecondary
                                )
                            }
                        }

                        if (r.estimatedMinutes > 0) {
                            Text(
                                text = DateFormatters.formatDuration(r.estimatedMinutes),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = c.labelSecondary
                            )
                        }

                        if (r.invoiceStatus != InvoiceStatus.NONE) {
                            val invColor = when (r.invoiceStatus) {
                                InvoiceStatus.PAID -> c.green
                                InvoiceStatus.OVERDUE -> c.red
                                InvoiceStatus.SENT -> c.blue
                                else -> c.slate
                            }
                            val amtText = if (r.invoiceAmount > 0) "$${r.invoiceAmount.toInt()} · " else ""
                            IosPillChip(
                                text = "$amtText${r.invoiceStatus.label}",
                                color = invColor
                            )
                        }

                        if (urgency != null && urgency.score >= 65) {
                            IosPillChip(
                                text = urgency.label,
                                color = if (urgency.score >= 75) c.red else c.gold
                            )
                        }

                        if (showListTag && list != null) {
                            Spacer(Modifier.weight(1f))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(c.accent(list.colorKey))
                                )
                                Text(
                                    text = list.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.labelSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Location / Tags / Quick Action buttons for businesspeople
                val hasExtras = r.location.isNotBlank() || r.tags.isNotEmpty() ||
                    r.phone.isNotBlank() || r.email.isNotBlank() || r.url.isNotBlank() ||
                    (!r.isCompleted && r.estimatedMinutes >= 10)
                if (hasExtras && !r.isCompleted) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (r.phone.isNotBlank()) {
                            IosPillChip(
                                text = "Call",
                                color = c.green,
                                icon = Icons.Rounded.Call,
                                onClick = { onQuickAction(QuickActionType.CALL, r.phone) }
                            )
                        }
                        if (r.email.isNotBlank()) {
                            IosPillChip(
                                text = "Email",
                                color = c.blue,
                                icon = Icons.Rounded.Email,
                                onClick = { onQuickAction(QuickActionType.EMAIL, r.email) }
                            )
                        }
                        if (r.url.isNotBlank()) {
                            IosPillChip(
                                text = "Open",
                                color = c.indigo,
                                icon = Icons.Rounded.Link,
                                onClick = { onQuickAction(QuickActionType.URL, r.url) }
                            )
                        }
                        if (r.estimatedMinutes >= 10) {
                            IosPillChip(
                                text = "Focus",
                                color = c.purple,
                                icon = Icons.Rounded.Timer,
                                onClick = onFocus
                            )
                        }
                        if (r.phone.isBlank() && r.email.isBlank() && r.url.isBlank() && r.location.isNotBlank()) {
                            IosPillChip(
                                text = r.location,
                                color = c.slate,
                                icon = Icons.Rounded.LocationOn
                            )
                        }
                        if (r.tags.isNotEmpty() && r.phone.isBlank() && r.email.isBlank()) {
                            Text(
                                text = r.tags.take(2).joinToString(" ") { "#$it" },
                                style = MaterialTheme.typography.labelSmall,
                                color = c.teal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwipeActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(66.dp)
            .fillMaxHeight()
            .background(color)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White
        )
    }
}

enum class QuickActionType {
    CALL, EMAIL, URL
}
