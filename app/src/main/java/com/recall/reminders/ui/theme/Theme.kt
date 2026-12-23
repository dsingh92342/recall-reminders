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

private val DarkRecallColors = RecallColors(
    isDark = true,
    background = Color(0xFF0A0A0C),       // Linear Obsidian
    surface = Color(0xFF121216),          // Elevated card
    surfaceSecondary = Color(0xFF181920), // Input / nested block
    surfaceTertiary = Color(0xFF20212A),  // Pill / pressed
    chromeBackground = Color(0xEE0D0E12), // Frosted dark bar
    separator = Color(0xFF22232A),        // Crisp 1dp hairline
    borderSubtle = Color(0xFF22232A),
    labelPrimary = Color(0xFFEDEDEF),
    labelSecondary = Color(0xFF8A8F98),
    labelTertiary = Color(0xFF555963),
    gold = Color(0xFFF5A623),
    blue = Color(0xFF5E6AD2),             // Linear Electric Indigo
    red = Color(0xFFE5484D),
    orange = Color(0xFFF5A623),
    yellow = Color(0xFFF2C94C),
    green = Color(0xFF30A46C),
    teal = Color(0xFF2DD4BF),
    indigo = Color(0xFF5E6AD2),
    purple = Color(0xFF8E4EC6),
    pink = Color(0xFFE93D82),
    slate = Color(0xFF6F7682)
)

private val LightRecallColors = DarkRecallColors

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
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = true
    val recallColors = DarkRecallColors

    val materialColors = darkColorScheme(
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

    CompositionLocalProvider(LocalRecallColors provides recallColors) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = RecallTypography,
            content = content
        )
    }
}
