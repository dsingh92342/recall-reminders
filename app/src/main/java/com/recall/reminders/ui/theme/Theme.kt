package com.recall.reminders.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.recall.reminders.data.IosColorKey
import com.recall.reminders.data.Priority
import com.recall.reminders.data.ThemeMode

@Immutable
data class RecallColors(
    val isDark: Boolean,
    val background: Color,          // iOS Grouped Background (#F2F2F7 / #000000)
    val surface: Color,             // Elevated Card (#FFFFFF / #1C1C1E)
    val surfaceSecondary: Color,    // Nested group / input (#F2F2F7 / #2C2C2E)
    val surfaceTertiary: Color,     // Pressed / pill bg (#E5E5EA / #3A3A3C)
    val chromeBackground: Color,    // Frosted top/bottom bar tint
    val separator: Color,           // Hairline divider (#C6C6C8 / #38383A)
    val labelPrimary: Color,        // #000000 / #FFFFFF
    val labelSecondary: Color,      // #8E8E93
    val labelTertiary: Color,       // #AEAEB2 / #636366
    val blue: Color,
    val red: Color,
    val orange: Color,
    val yellow: Color,
    val green: Color,
    val teal: Color,
    val indigo: Color,
    val purple: Color,
    val pink: Color,
    val slate: Color
) {
    fun accent(key: IosColorKey): Color = when (key) {
        IosColorKey.BLUE -> blue
        IosColorKey.RED -> red
        IosColorKey.ORANGE -> orange
        IosColorKey.YELLOW -> yellow
        IosColorKey.GREEN -> green
        IosColorKey.TEAL -> teal
        IosColorKey.INDIGO -> indigo
        IosColorKey.PURPLE -> purple
        IosColorKey.PINK -> pink
        IosColorKey.SLATE -> slate
    }

    fun accent(key: String): Color = accent(IosColorKey.fromKey(key))

    fun priorityColor(priority: Priority): Color = when (priority) {
        Priority.URGENT -> red
        Priority.HIGH -> orange
        Priority.MEDIUM -> blue
        Priority.LOW -> slate
        Priority.NONE -> labelTertiary
    }
}

private val LightRecallColors = RecallColors(
    isDark = false,
    background = Color(0xFFF2F2F7),
    surface = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFF2F2F7),
    surfaceTertiary = Color(0xFFE5E5EA),
    chromeBackground = Color(0xE8F7F7FA),
    separator = Color(0xFFD1D1D6),
    labelPrimary = Color(0xFF000000),
    labelSecondary = Color(0xFF6E6E73),
    labelTertiary = Color(0xFFAEAEB2),
    blue = Color(0xFF007AFF),
    red = Color(0xFFFF3B30),
    orange = Color(0xFFFF9500),
    yellow = Color(0xFFFFCC00),
    green = Color(0xFF34C759),
    teal = Color(0xFF30B0C7),
    indigo = Color(0xFF5856D6),
    purple = Color(0xFFAF52DE),
    pink = Color(0xFFFF2D55),
    slate = Color(0xFF636366)
)

private val DarkRecallColors = RecallColors(
    isDark = true,
    background = Color(0xFF000000),
    surface = Color(0xFF1C1C1E),
    surfaceSecondary = Color(0xFF2C2C2E),
    surfaceTertiary = Color(0xFF3A3A3C),
    chromeBackground = Color(0xE8161618),
    separator = Color(0xFF38383A),
    labelPrimary = Color(0xFFFFFFFF),
    labelSecondary = Color(0xFF98989D),
    labelTertiary = Color(0xFF636366),
    blue = Color(0xFF0A84FF),
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    yellow = Color(0xFFFFD60A),
    green = Color(0xFF30D158),
    teal = Color(0xFF40CBE0),
    indigo = Color(0xFF5E5CE6),
    purple = Color(0xFFBF5AF2),
    pink = Color(0xFFFF375F),
    slate = Color(0xFF98989D)
)

val LocalRecallColors = staticCompositionLocalOf { LightRecallColors }

object RecallTheme {
    val colors: RecallColors
        @Composable get() = LocalRecallColors.current
}

private val RecallTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.15).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun RecallTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val recallColors = if (isDark) DarkRecallColors else LightRecallColors

    val materialColors = if (isDark) {
        darkColorScheme(
            primary = recallColors.blue,
            secondary = recallColors.indigo,
            background = recallColors.background,
            surface = recallColors.surface,
            surfaceVariant = recallColors.surfaceSecondary,
            onPrimary = Color.White,
            onBackground = recallColors.labelPrimary,
            onSurface = recallColors.labelPrimary,
            onSurfaceVariant = recallColors.labelSecondary,
            error = recallColors.red
        )
    } else {
        lightColorScheme(
            primary = recallColors.blue,
            secondary = recallColors.indigo,
            background = recallColors.background,
            surface = recallColors.surface,
            surfaceVariant = recallColors.surfaceSecondary,
            onPrimary = Color.White,
            onBackground = recallColors.labelPrimary,
            onSurface = recallColors.labelPrimary,
            onSurfaceVariant = recallColors.labelSecondary,
            error = recallColors.red
        )
    }

    CompositionLocalProvider(LocalRecallColors provides recallColors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = RecallTypography,
            content = content
        )
    }
}
