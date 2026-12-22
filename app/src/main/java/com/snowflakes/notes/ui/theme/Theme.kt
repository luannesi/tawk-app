package com.snowflakes.notes.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Tokens da família de apps (estilo minimalista, claro e escuro). */
@Immutable
data class Tokens(
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val text: Color,
    val text2: Color,
    val border: Color,
    val borderStrong: Color,
    val accent: Color,
    val onAccent: Color,
    val accentTint: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
)

val LightTokens = Tokens(
    bg = Color(0xFFFAFAF9),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF2F2F0),
    text = Color(0xFF1A1A1A),
    text2 = Color(0xFF6B6B68),
    border = Color(0xFFE4E4E2),
    borderStrong = Color(0xFFC4C4C0),
    accent = Color(0xFF2F6FEB),
    onAccent = Color(0xFFFFFFFF),
    accentTint = Color(0x1A2F6FEB),
    success = Color(0xFF2E7D32),
    warning = Color(0xFFB26A00),
    danger = Color(0xFFC62828),
)

val DarkTokens = Tokens(
    bg = Color(0xFF121212),
    surface = Color(0xFF1A1A1A),
    surface2 = Color(0xFF232323),
    text = Color(0xFFEDEDED),
    text2 = Color(0xFF9A9A96),
    border = Color(0xFF2A2A2A),
    borderStrong = Color(0xFF4A4A4A),
    accent = Color(0xFF6C9BFF),
    onAccent = Color(0xFF0B0B0B),
    accentTint = Color(0x296C9BFF),
    success = Color(0xFF6FCF73),
    warning = Color(0xFFF2B24B),
    danger = Color(0xFFFF7B72),
)

val LocalTokens = staticCompositionLocalOf { LightTokens }

object AppTheme {
    val tokens: Tokens
        @Composable @ReadOnlyComposable get() = LocalTokens.current
}

/** Espaços da grade de 8 pontos. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

private fun scheme(t: Tokens, dark: Boolean) = if (dark) {
    darkColorScheme(
        primary = t.accent, onPrimary = t.onAccent,
        primaryContainer = t.accentTint, onPrimaryContainer = t.accent,
        secondary = t.accent, onSecondary = t.onAccent,
        secondaryContainer = t.accentTint, onSecondaryContainer = t.accent,
        tertiary = t.success, onTertiary = t.onAccent,
        background = t.bg, onBackground = t.text,
        surface = t.bg, onSurface = t.text,
        surfaceVariant = t.surface2, onSurfaceVariant = t.text2,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = t.surface, surfaceContainerLow = t.surface,
        surfaceContainer = t.surface, surfaceContainerHigh = t.surface, surfaceContainerHighest = t.surface2,
        surfaceBright = t.surface, surfaceDim = t.bg,
        outline = t.borderStrong, outlineVariant = t.border,
        error = t.danger, onError = t.onAccent,
        errorContainer = t.danger.copy(alpha = 0.12f), onErrorContainer = t.danger,
    )
} else {
    lightColorScheme(
        primary = t.accent, onPrimary = t.onAccent,
        primaryContainer = t.accentTint, onPrimaryContainer = t.accent,
        secondary = t.accent, onSecondary = t.onAccent,
        secondaryContainer = t.accentTint, onSecondaryContainer = t.accent,
        tertiary = t.success, onTertiary = t.onAccent,
        background = t.bg, onBackground = t.text,
        surface = t.bg, onSurface = t.text,
        surfaceVariant = t.surface2, onSurfaceVariant = t.text2,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = t.surface, surfaceContainerLow = t.surface,
        surfaceContainer = t.surface, surfaceContainerHigh = t.surface, surfaceContainerHighest = t.surface2,
        surfaceBright = t.surface, surfaceDim = t.bg,
        outline = t.borderStrong, outlineVariant = t.border,
        error = t.danger, onError = t.onAccent,
        errorContainer = t.danger.copy(alpha = 0.12f), onErrorContainer = t.danger,
    )
}

// Escala da família: 24 título, 22 valor, 15 corpo, 13 apoio, 12 legenda. Pesos 400 e 500.
private val regular = FontWeight.Normal
private val medium = FontWeight.Medium
private val AppTypography = Typography(
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = medium),
    titleLarge = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = medium),
    titleMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = medium),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = medium),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = regular),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 24.sp, fontWeight = regular),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 20.sp, fontWeight = regular),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 16.sp, fontWeight = medium),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = regular),
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun SnowflakesTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val tokens = if (dark) DarkTokens else LightTokens
    androidx.compose.runtime.CompositionLocalProvider(LocalTokens provides tokens) {
        MaterialTheme(
            colorScheme = scheme(tokens, dark),
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}
