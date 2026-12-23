package com.recall.reminders.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.ReminderListEntity
import com.recall.reminders.data.SmartListType
import com.recall.reminders.domain.DateFormatters
import com.recall.reminders.ui.components.IosGroupedCard
import com.recall.reminders.ui.components.IosGroupedRow
import com.recall.reminders.ui.components.IosHairline
import com.recall.reminders.ui.components.IosIconBadge
import com.recall.reminders.ui.components.IosSectionHeader
import com.recall.reminders.ui.theme.RecallTheme
import com.recall.reminders.ui.theme.listIconVector
import com.recall.reminders.ui.theme.tintColor
import com.recall.reminders.ui.theme.toVector

data class HomeStats(
    val todayCount: Int,
    val scheduledCount: Int,
    val allCount: Int,
    val flaggedCount: Int,
    val urgentCount: Int,
    val completedCount: Int,
    val overdueCount: Int,
    val todayFocusMinutes: Int,
    val listCounts: Map<Long, Int>,
    val tags: List<Pair<String, Int>>
)

@Composable
fun HomeScreen(
    lists: List<ReminderListEntity>,
    stats: HomeStats,
    userName: String,
    showMorningBrief: Boolean,
    contentPadding: PaddingValues,
    onOpenSmartList: (SmartListType) -> Unit,
    onOpenList: (ReminderListEntity) -> Unit,
    onEditList: (ReminderListEntity) -> Unit,
    onOpenTag: (String) -> Unit,
    onAddList: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuickCapture: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenWeeklyReview: () -> Unit = {},
    onOpenCommandPalette: () -> Unit = {}
) {
    val c = RecallTheme.colors
    val pinnedLists = lists.filter { it.isPinned }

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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Notion + Linear Workspace Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = (DateFormatters.greetingForHour() + if (userName.isNotBlank()) " · $userName" else "").uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.0.sp
                        ),
                        color = c.labelSecondary
                    )
                    Text(
                        text = "Recall",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp),
                        color = c.labelPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Linear Command-K Pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surface)
                            .border(1.dp, c.borderSubtle, RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenCommandPalette)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Command Palette",
                            tint = c.labelSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "⌘K",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = c.labelSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surface)
                            .border(1.dp, c.borderSubtle, RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenTemplates),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Templates",
                            tint = c.indigo,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.surface)
                            .border(1.dp, c.borderSubtle, RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = c.labelSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        // Linear Triage & Executive Brief Card
        if (showMorningBrief) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenSmartList(SmartListType.TODAY) },
                    shape = RoundedCornerShape(16.dp),
                    color = c.surface,
                    border = BorderStroke(1.dp, c.borderSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (stats.overdueCount > 0) c.red else c.indigo)
                                )
                                Text(
                                    text = "TRIAGE & BRIEF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.1.sp,
                                        fontFamily = FontFamily.Monospace
                                    ),
                                    color = c.labelSecondary
                                )
                            }
                            if (stats.todayFocusMinutes > 0) {
                                Text(
                                    text = "~${DateFormatters.formatDuration(stats.todayFocusMinutes)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = c.indigo
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val headline = when {
                            stats.todayCount == 0 && stats.overdueCount == 0 ->
                                "Inbox zero. Workspace is clear."
                            stats.overdueCount > 0 ->
                                "${stats.overdueCount} overdue · ${stats.todayCount} due today"
                            else ->
                                "${stats.todayCount} active ${if (stats.todayCount == 1) "issue" else "issues"} today"
                        }
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp
                            ),
                            color = c.labelPrimary
                        )
                        Spacer(Modifier.height(12.dp))
                        // Linear-style compact metric bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(c.surfaceSecondary)
                                .border(1.dp, c.borderSubtle, RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LinearKpi("TODAY", stats.todayCount.toString(), c.labelPrimary)
                            LinearKpi("OVERDUE", stats.overdueCount.toString(), if (stats.overdueCount > 0) c.red else c.labelTertiary)
                            LinearKpi("URGENT", stats.urgentCount.toString(), if (stats.urgentCount > 0) c.orange else c.labelTertiary)
                            LinearKpi("FLAGGED", stats.flaggedCount.toString(), c.indigo)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.indigo)
                                    .clickable { onOpenSmartList(SmartListType.TODAY) }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (stats.overdueCount > 0) "Triage Overdue" else "Open Today",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surfaceSecondary)
                                    .border(1.dp, c.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenQuickCapture)
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = c.labelPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "New Task",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.labelPrimary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surfaceSecondary)
                                    .border(1.dp, c.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onOpenWeeklyReview)
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Review",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = c.labelSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Sleek Linear Metric Pills (replaces Apple 2x3 circles)
        item {
            val pills = listOf(
                SmartListType.TODAY to stats.todayCount,
                SmartListType.URGENT to stats.urgentCount,
                SmartListType.SCHEDULED to stats.scheduledCount,
                SmartListType.FLAGGED to stats.flaggedCount,
                SmartListType.ALL to stats.allCount,
                SmartListType.COMPLETED to stats.completedCount
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pills.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (type, count) ->
                            LinearViewPill(
                                type = type,
                                count = count,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenSmartList(type) }
                            )
                        }
                    }
                }
            }
        }

        // Notion-style Pinned Pages
        if (pinnedLists.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Favorites")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pinnedLists.forEach { list ->
                            val tint = c.accent(list.colorKey)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = c.surface,
                                border = BorderStroke(1.dp, c.borderSubtle),
                                modifier = Modifier.clickable { onOpenList(list) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IosIconBadge(
                                        icon = listIconVector(list.iconKey),
                                        color = tint,
                                        size = 24.dp,
                                        iconSize = 13.dp,
                                        isCircle = false
                                    )
                                    Text(
                                        text = list.name,
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                        color = c.labelPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${stats.listCounts[list.id] ?: 0}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = c.labelTertiary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = null,
                                        tint = c.labelTertiary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notion-style Workspace Lists
        item {
            Column {
                IosSectionHeader(
                    text = "Workspace",
                    trailing = "+ New Page",
                    onTrailingClick = onAddList
                )
                IosGroupedCard(cornerRadius = 14.dp) {
                    lists.forEachIndexed { idx, list ->
                        val count = stats.listCounts[list.id] ?: 0
                        IosGroupedRow(
                            title = list.name,
                            leading = {
                                IosIconBadge(
                                    icon = listIconVector(list.iconKey),
                                    color = c.accent(list.colorKey),
                                    size = 28.dp,
                                    iconSize = 15.dp,
                                    isCircle = false
                                )
                            },
                            trailing = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = c.labelSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.MoreHoriz,
                                        contentDescription = "Edit list",
                                        tint = c.labelTertiary,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .clickable { onEditList(list) }
                                            .padding(1.dp)
                                    )
                                }
                            },
                            onClick = { onOpenList(list) }
                        )
                        if (idx < lists.lastIndex) IosHairline(startIndent = 54.dp)
                    }
                }
            }
        }

        // Compact Tags Strip
        if (stats.tags.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Labels")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        stats.tags.forEach { (tag, count) ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.surface)
                                    .border(1.dp, c.borderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { onOpenTag(tag) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = c.indigo,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.labelPrimary
                                )
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = c.labelTertiary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinearKpi(
    label: String,
    value: String,
    valueColor: Color
) {
    val c = RecallTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                letterSpacing = 0.6.sp
            ),
            color = c.labelTertiary
        )
    }
}

@Composable
private fun LinearViewPill(
    type: SmartListType,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = RecallTheme.colors
    val tint = type.tintColor()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMedium),
        label = "pill_spring"
    )

    Surface(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(12.dp),
        color = c.surface,
        border = BorderStroke(1.dp, c.borderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = type.toVector(),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = type.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = c.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    fontFeatureSettings = "tnum",
                    fontWeight = FontWeight.SemiBold
                ),
                color = c.labelSecondary
            )
        }
    }
}
