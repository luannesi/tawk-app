package br.luan.familia

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) { SYSTEM("Sistema"), LIGHT("Claro"), DARK("Escuro") }

private val LocalTokens = staticCompositionLocalOf { LightTokens }

object Familia {
    val tokens: Tokens
        @Composable @ReadOnlyComposable
        get() = LocalTokens.current
}

private fun scheme(t: Tokens, dark: Boolean): ColorScheme =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = t.accent,
        onPrimary = t.onAccent,
        primaryContainer = t.accentTint,
        onPrimaryContainer = t.accent,
        inversePrimary = t.accent,
        secondary = t.text2,
        onSecondary = t.bg,
        secondaryContainer = t.surface2,
        onSecondaryContainer = t.text,
        tertiary = t.accent,
        onTertiary = t.onAccent,
        tertiaryContainer = t.accentTint,
        onTertiaryContainer = t.accent,
        background = t.bg,
        onBackground = t.text,
        surface = t.bg,
        onSurface = t.text,
        surfaceVariant = t.surface2,
        onSurfaceVariant = t.text2,
        surfaceTint = Color.Transparent,
        surfaceBright = t.surface,
        surfaceDim = t.bg,
        surfaceContainerLowest = t.surface,
        surfaceContainerLow = t.surface,
        surfaceContainer = t.surface,
        surfaceContainerHigh = t.surface,
        surfaceContainerHighest = t.surface2,
        inverseSurface = t.text,
        inverseOnSurface = t.bg,
        outline = t.borderStrong,
        outlineVariant = t.border,
        error = t.danger,
        onError = t.onAccent,
        errorContainer = t.danger.copy(alpha = 0.12f),
        onErrorContainer = t.danger,
    )

private fun style(size: Int, line: Int, weight: FontWeight) = TextStyle(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight)

private val regular = FontWeight.Normal
private val medium = FontWeight.Medium

/** Escala: 44 destaque, 24 título, 22 valor, 15 corpo, 13 apoio e 12 legenda. Pesos 400 e 500. */
private val FamiliaTypography =
    Typography(
        displayLarge = style(44, 52, medium),
        displayMedium = style(44, 52, medium),
        displaySmall = style(44, 52, medium),
        headlineLarge = style(24, 32, medium),
        headlineMedium = style(24, 32, medium),
        headlineSmall = style(22, 28, medium),
        titleLarge = style(22, 28, medium),
        titleMedium = style(15, 22, medium),
        titleSmall = style(13, 18, medium),
        bodyLarge = style(15, 22, regular),
        bodyMedium = style(13, 18, regular),
        bodySmall = style(12, 16, regular),
        labelLarge = style(15, 20, medium),
        labelMedium = style(13, 18, medium),
        labelSmall = style(12, 16, medium),
    )

/** Algarismos de largura fixa, para quantidades e contadores que mudam. */
fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

/** Raio 10 em controles e 16 em cartões e janelas. */
private val FamiliaShapes =
    Shapes(
        extraSmall = RoundedCornerShape(10.dp),
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(16.dp),
    )

@Composable
fun ThemeMode.isDark(): Boolean =
    when (this) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

/** Tema único da família. [colors] só é usado pelo app que oferece as cores do sistema como opção. */
@Composable
fun FamiliaTheme(dark: Boolean = isSystemInDarkTheme(), colors: ColorScheme? = null, content: @Composable () -> Unit) {
    val tokens = if (dark) DarkTokens else LightTokens
    SystemBars(dark)
    CompositionLocalProvider(LocalTokens provides tokens) {
        MaterialTheme(
            colorScheme = colors ?: scheme(tokens, dark),
            typography = FamiliaTypography,
            shapes = FamiliaShapes,
            content = content,
        )
    }
}

/** Ícones das barras do Android de acordo com o tema do app, que pode ser diferente do tema do sistema. */
@Composable
private fun SystemBars(dark: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, dark) {
        val window = view.context.activity()?.window ?: return@DisposableEffect onDispose {}
        val bars = WindowCompat.getInsetsController(window, view)
        val status = bars.isAppearanceLightStatusBars
        val navigation = bars.isAppearanceLightNavigationBars
        bars.isAppearanceLightStatusBars = !dark
        bars.isAppearanceLightNavigationBars = !dark
        // Uma tela com tema próprio (a câmera, por exemplo) devolve as barras como estavam.
        onDispose {
            bars.isAppearanceLightStatusBars = status
            bars.isAppearanceLightNavigationBars = navigation
        }
    }
}

private tailrec fun Context.activity(): Activity? =
    when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.activity()
        else -> null
    }
