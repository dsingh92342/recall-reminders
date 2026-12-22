package com.recall.reminders.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    onOpenQuickCapture: () -> Unit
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
        // Large iOS Title Bar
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
                        text = DateFormatters.greetingForHour() + if (userName.isNotBlank()) ", $userName" else "",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = c.labelSecondary
                    )
                    Text(
                        text = "Recall",
                        style = MaterialTheme.typography.displayLarge,
                        color = c.labelPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c.surface)
                            .clickable(onClick = onOpenTemplates),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Templates",
                            tint = c.blue,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(c.surface)
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = c.labelPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // Executive Morning Brief Card
        if (showMorningBrief) {
            item {
                val gradient = if (c.isDark) {
                    Brush.linearGradient(listOf(Color(0xFF1A2952), Color(0xFF2B1F54)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF007AFF), Color(0xFF5856D6)))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(gradient)
                        .clickable { onOpenSmartList(SmartListType.TODAY) }
                        .padding(18.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "EXECUTIVE BRIEF",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            if (stats.todayFocusMinutes > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "~${DateFormatters.formatDuration(stats.todayFocusMinutes)} focus",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val headline = when {
                            stats.todayCount == 0 && stats.overdueCount == 0 ->
                                "You're completely clear today."
                            stats.overdueCount > 0 ->
                                "${stats.todayCount} due today · ${stats.overdueCount} overdue"
                            else ->
                                "${stats.todayCount} key ${if (stats.todayCount == 1) "task" else "tasks"} lined up today"
                        }
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp
                            ),
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        val sub = when {
                            stats.overdueCount > 0 -> "Review overdue items first to stay ahead of client deadlines."
                            stats.todayCount > 0 -> "Tap to focus, call clients, or clear quick follow-ups."
                            else -> "Tap Quick Add to capture ideas before they slip away."
                        }
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                            color = Color.White.copy(alpha = 0.82f)
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White)
                                    .clickable { onOpenSmartList(SmartListType.TODAY) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Open Today",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF0056CC)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = Color(0xFF0056CC),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .clickable(onClick = onOpenQuickCapture)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Quick Add",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Apple Reminders Signature 2x3 Smart List Grid
        item {
            val tiles = listOf(
                SmartListType.TODAY to stats.todayCount,
                SmartListType.SCHEDULED to stats.scheduledCount,
                SmartListType.ALL to stats.allCount,
                SmartListType.FLAGGED to stats.flaggedCount,
                SmartListType.URGENT to stats.urgentCount,
                SmartListType.COMPLETED to stats.completedCount
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                tiles.chunked(2).forEach { rowPair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowPair.forEach { (type, count) ->
                            SmartListTile(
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

        // Pinned Lists quick bar
        if (pinnedLists.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Pinned")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pinnedLists.forEach { list ->
                            val tint = c.accent(list.colorKey)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = c.surface,
                                shadowElevation = if (c.isDark) 0.dp else 0.5.dp,
                                modifier = Modifier.clickable { onOpenList(list) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IosIconBadge(
                                        icon = listIconVector(list.iconKey),
                                        color = tint,
                                        size = 26.dp,
                                        iconSize = 14.dp
                                    )
                                    Column {
                                        Text(
                                            text = list.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = c.labelPrimary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = "${stats.listCounts[list.id] ?: 0} open",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = c.labelSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = null,
                                        tint = c.labelTertiary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // My Lists Inset Grouped Card
        item {
            Column {
                IosSectionHeader(
                    text = "My Lists",
                    trailing = "Add List",
                    onTrailingClick = onAddList
                )
                IosGroupedCard {
                    lists.forEachIndexed { idx, list ->
                        val count = stats.listCounts[list.id] ?: 0
                        IosGroupedRow(
                            title = list.name,
                            leading = {
                                IosIconBadge(
                                    icon = listIconVector(list.iconKey),
                                    color = c.accent(list.colorKey),
                                    size = 32.dp,
                                    iconSize = 17.dp
                                )
                            },
                            trailing = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFeatureSettings = "tnum",
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = c.labelSecondary
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.MoreHoriz,
                                        contentDescription = "Edit list",
                                        tint = c.labelTertiary,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .clickable { onEditList(list) }
                                            .padding(2.dp)
                                    )
                                }
                            },
                            onClick = { onOpenList(list) }
                        )
                        if (idx < lists.lastIndex) IosHairline(startIndent = 58.dp)
                    }
                }
            }
        }

        // Dynamic Tags strip
        if (stats.tags.isNotEmpty()) {
            item {
                Column {
                    IosSectionHeader(text = "Tags")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        stats.tags.forEach { (tag, count) ->
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(c.surface)
                                    .clickable { onOpenTag(tag) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tag,
                                    contentDescription = null,
                                    tint = c.teal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = c.labelPrimary
                                )
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = c.labelSecondary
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
private fun SmartListTile(
    type: SmartListType,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = RecallTheme.colors
    val tint = type.tintColor()

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = c.surface,
        tonalElevation = 0.dp,
        shadowElevation = if (c.isDark) 0.dp else 0.7.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IosIconBadge(
                    icon = type.toVector(),
                    color = tint,
                    size = 32.dp,
                    iconSize = 18.dp
                )
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.headlineLarge,
                    color = c.labelPrimary
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = type.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.5.sp
                ),
                color = c.labelSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
