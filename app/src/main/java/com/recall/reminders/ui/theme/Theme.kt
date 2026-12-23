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
    val background: Color,          // Executive Obsidian / Warm Alabaster
    val surface: Color,             // Elevated Card
    val surfaceSecondary: Color,    // Nested group / input
    val surfaceTertiary: Color,     // Pressed / pill bg
    val chromeBackground: Color,    // Frosted top/bottom bar tint
    val separator: Color,           // Hairline divider
    val borderSubtle: Color,        // Linear-style 1dp card outline
    val labelPrimary: Color,        // Crisp primary text
    val labelSecondary: Color,      // Muted metadata text
    val labelTertiary: Color,       // Subtle hint text
    val gold: Color,                // Executive champagne gold accent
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
    background = Color(0xFFF4F5F8),
    surface = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFECEEF3),
    surfaceTertiary = Color(0xFFE2E5EC),
    chromeBackground = Color(0xEEF6F7FA),
    separator = Color(0xFFE0E3EB),
    borderSubtle = Color(0xFFE5E8F0),
    labelPrimary = Color(0xFF11131A),
    labelSecondary = Color(0xFF5F6575),
    labelTertiary = Color(0xFF9AA0B0),
    gold = Color(0xFFB58A1E),
    blue = Color(0xFF2563EB),
    red = Color(0xFFDC2626),
    orange = Color(0xFFD97706),
    yellow = Color(0xFFCA8A04),
    green = Color(0xFF059669),
    teal = Color(0xFF0D9488),
    indigo = Color(0xFF4F46E5),
    purple = Color(0xFF7C3AED),
    pink = Color(0xFFDB2777),
    slate = Color(0xFF64748B)
)

private val DarkRecallColors = RecallColors(
    isDark = true,
    background = Color(0xFF0B0C10),
    surface = Color(0xFF14161D),
    surfaceSecondary = Color(0xFF1C1F29),
    surfaceTertiary = Color(0xFF262A36),
    chromeBackground = Color(0xEE101218),
    separator = Color(0xFF262B38),
    borderSubtle = Color(0xFF232734),
    labelPrimary = Color(0xFFF4F5F8),
    labelSecondary = Color(0xFF9198A8),
    labelTertiary = Color(0xFF5D6475),
    gold = Color(0xFFE0B85A),
    blue = Color(0xFF5B9BFF),
    red = Color(0xFFFF5C5C),
    orange = Color(0xFFF5A623),
    yellow = Color(0xFFF2C94C),
    green = Color(0xFF34D399),
    teal = Color(0xFF2DD4BF),
    indigo = Color(0xFF7B78FF),
    purple = Color(0xFFA78BFA),
    pink = Color(0xFFF472B6),
    slate = Color(0xFF8B93A7)
)

val LocalRecallColors = staticCompositionLocalOf { DarkRecallColors }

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
