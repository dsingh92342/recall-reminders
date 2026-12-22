package com.recall.reminders.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AllInbox
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Work
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.recall.reminders.data.ListIconKey
import com.recall.reminders.data.SmartListType

fun ListIconKey.toVector(): ImageVector = when (this) {
    ListIconKey.LIST -> Icons.AutoMirrored.Rounded.FormatListBulleted
    ListIconKey.INBOX -> Icons.Rounded.Inbox
    ListIconKey.BRIEFCASE -> Icons.Rounded.Work
    ListIconKey.PEOPLE -> Icons.Rounded.Groups
    ListIconKey.RECEIPT -> Icons.Rounded.ReceiptLong
    ListIconKey.CALENDAR -> Icons.Rounded.CalendarMonth
    ListIconKey.LIGHTBULB -> Icons.Rounded.Lightbulb
    ListIconKey.ROCKET -> Icons.Rounded.RocketLaunch
    ListIconKey.FLAG -> Icons.Rounded.Flag
    ListIconKey.HOME -> Icons.Rounded.Home
    ListIconKey.STAR -> Icons.Rounded.Star
    ListIconKey.PHONE -> Icons.Rounded.Phone
    ListIconKey.DOCUMENT -> Icons.Rounded.Description
    ListIconKey.SHIELD -> Icons.Rounded.Shield
    ListIconKey.CART -> Icons.Rounded.ShoppingBag
    ListIconKey.HEART -> Icons.Rounded.Favorite
}

fun listIconVector(key: String): ImageVector = ListIconKey.fromKey(key).toVector()

fun SmartListType.toVector(): ImageVector = when (this) {
    SmartListType.TODAY -> Icons.Rounded.Today
    SmartListType.SCHEDULED -> Icons.Rounded.CalendarMonth
    SmartListType.ALL -> Icons.Rounded.AllInbox
    SmartListType.FLAGGED -> Icons.Rounded.Flag
    SmartListType.URGENT -> Icons.Rounded.PriorityHigh
    SmartListType.COMPLETED -> Icons.Rounded.CheckCircle
}

@Composable
fun SmartListType.tintColor(): Color {
    val c = RecallTheme.colors
    return when (this) {
        SmartListType.TODAY -> c.blue
        SmartListType.SCHEDULED -> c.red
        SmartListType.ALL -> if (c.isDark) Color(0xFF8E8E93) else Color(0xFF3A3A3C)
        SmartListType.FLAGGED -> c.orange
        SmartListType.URGENT -> c.pink
        SmartListType.COMPLETED -> c.green
    }
}
