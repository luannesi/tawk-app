@file:OptIn(ExperimentalMaterial3Api::class)

package com.snowflakes.notes.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.snowflakes.notes.ui.theme.AppTheme
import com.snowflakes.notes.ui.theme.Space

/** Cartão plano: superfície, linha fina, raio 16. Sem sombra. */
@Composable
fun AppCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val t = AppTheme.tokens
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .background(t.surface, shape)
            .border(BorderStroke(1.dp, t.border), shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(Space.l),
        content = content,
    )
}

/** Rótulo de seção: 12 sp, cor de apoio, frase em minúsculas. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = AppTheme.tokens.text2,
        modifier = modifier.padding(start = Space.l, end = Space.l, top = Space.xl, bottom = Space.s),
    )
}

/** Ícone de interface: traço fino, 20 dp, cor de apoio. */
@Composable
fun LineIcon(icon: ImageVector, description: String?, modifier: Modifier = Modifier) {
    Icon(icon, description, modifier.size(20.dp), tint = AppTheme.tokens.text2)
}

/** Linha de escolha única com check discreto. */
@Composable
fun ChoiceRow(label: String, selected: Boolean, summary: String? = null, inset: Dp = Space.l, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = inset, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (summary != null) {
                Text(summary, style = MaterialTheme.typography.bodySmall, color = AppTheme.tokens.text2)
            }
        }
        if (selected) Icon(Icons.Outlined.Check, "Selecionado", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
    }
}

/** Faixa de aviso: fundo da cor do status a 12% e frase curta. */
@Composable
fun InlineNotice(text: String, modifier: Modifier = Modifier) {
    val t = AppTheme.tokens
    Box(
        modifier.fillMaxWidth().background(t.accentTint, RoundedCornerShape(10.dp)).padding(Space.m)
    ) { Text(text, style = MaterialTheme.typography.bodySmall, color = t.text) }
}

@Composable
fun appTopBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = MaterialTheme.colorScheme.background,
    scrolledContainerColor = MaterialTheme.colorScheme.background,
)

/** Chip de filtro: pílula; ativo = fundo accent-tint, texto e contorno accent. */
@Composable
fun AppFilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    val t = AppTheme.tokens
    androidx.compose.material3.FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = androidx.compose.foundation.shape.CircleShape,
        colors = androidx.compose.material3.FilterChipDefaults.filterChipColors(
            labelColor = t.text,
            selectedContainerColor = t.accentTint,
            selectedLabelColor = t.accent,
        ),
        border = androidx.compose.material3.FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = t.border,
            selectedBorderColor = t.accent,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp,
        ),
    )
}
