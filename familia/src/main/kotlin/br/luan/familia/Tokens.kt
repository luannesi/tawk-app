package br.luan.familia

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Cores da família. Regra 60/30/10: base neutra, texto e linhas, e um único destaque. */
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

val LightTokens =
    Tokens(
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

val DarkTokens =
    Tokens(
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

/** Espaços da grade de 8 pontos. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Margem lateral de todas as telas. */
    val screen = 24.dp
}

/** Medidas de controles e ícones. */
object Size {
    /** Menor área de toque. */
    val touch = 48.dp

    /** Ícone de interface, sempre em linha. */
    val icon = 20.dp
}
