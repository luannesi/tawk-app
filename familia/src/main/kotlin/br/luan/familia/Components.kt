package br.luan.familia

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Topo de todas as telas: voltar (quando houver), título e até duas ações. */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    backLabel: String = "Voltar",
    navigation: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val hasStart = onBack != null || navigation != null
    Row(
        modifier
            .fillMaxWidth()
            .background(Familia.tokens.bg)
            .statusBarsPadding()
            .heightIn(min = 64.dp)
            .padding(start = if (hasStart) Space.s else Space.screen, end = Space.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) IconAction(AppIcons.ArrowLeft, backLabel, onBack)
        navigation?.invoke()
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = if (hasStart) Space.s else 0.dp).semantics { heading() },
        )
        actions()
    }
}

/** Ícone de interface: linha fina, 20 dp, cor de apoio. */
@Composable
fun LineIcon(icon: ImageVector, description: String?, modifier: Modifier = Modifier, tint: Color = Familia.tokens.text2) {
    Icon(icon, description, modifier.size(Size.icon), tint = tint)
}

/** Ação só com ícone, com área de toque de 48 dp. */
@Composable
fun IconAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Familia.tokens.text2,
) {
    IconButton(onClick = onClick, modifier = modifier.size(Size.touch), enabled = enabled) {
        LineIcon(icon, description, tint = if (enabled) tint else Familia.tokens.borderStrong)
    }
}

/** Linha fina que separa itens. */
@Composable
fun ThinDivider(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 1.dp, color = Familia.tokens.border)

/** Cartão plano: superfície, linha fina, raio 16. Sem sombra. */
@Composable
fun AppCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val t = Familia.tokens
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(t.surface)
            .border(1.dp, t.border, shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(Space.l),
        content = content,
    )
}

/** Rótulo de seção: 13 sp, cor de apoio, só a primeira letra maiúscula. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, inset: Dp = Space.screen) {
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = Familia.tokens.text2,
        modifier = modifier.padding(start = inset, end = inset, top = Space.xl, bottom = Space.s).semantics { heading() },
    )
}

/** Linha com título, apoio e um espaço no fim. Base das linhas de ajuste. */
@Composable
fun AppRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: ImageVector? = null,
    inset: Dp = Space.screen,
    color: Color = Familia.tokens.text,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = inset, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            val tint = if (color == Familia.tokens.text) Familia.tokens.text2 else color
            LineIcon(icon, null, Modifier.padding(end = Space.l).size(Size.icon), tint)
        }
        if (leading != null) Row(Modifier.padding(end = Space.l)) { leading() }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = color)
            if (summary != null) Text(summary, style = MaterialTheme.typography.bodyMedium, color = Familia.tokens.text2)
        }
        if (trailing != null) Row(Modifier.padding(start = Space.l), verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

/** Linha tocável que abre algo ou executa uma ação. */
@Composable
fun ActionRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    icon: ImageVector? = null,
    inset: Dp = Space.screen,
    danger: Boolean = false,
) {
    AppRow(
        title,
        modifier.clickable(role = Role.Button, onClick = onClick),
        summary,
        icon,
        inset,
        color = if (danger) Familia.tokens.danger else Familia.tokens.text,
    )
}

/** Escolha única: a opção ativa mostra um check discreto. */
@Composable
fun ChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    inset: Dp = Space.screen,
    selectedLabel: String = "Selecionado",
) {
    AppRow(
        label,
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        summary,
        inset = inset,
    ) {
        if (selected) LineIcon(AppIcons.Check, selectedLabel, tint = Familia.tokens.accent) else Row(Modifier.width(Size.icon)) {}
    }
}

/** Liga e desliga. A linha inteira responde ao toque. */
@Composable
fun SwitchRow(
    title: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    inset: Dp = Space.screen,
) {
    AppRow(title, modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onChange), summary, inset = inset) {
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Botão primário: no máximo um por tela. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    danger: Boolean = false,
) {
    val t = Familia.tokens
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = Size.touch),
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        elevation = null,
        contentPadding = ButtonPadding,
        colors =
            ButtonDefaults.buttonColors(
                containerColor = if (danger) t.danger else MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) { ButtonContent(text, icon) }
}

/** Botão secundário: só contorno. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true) {
    val t = Familia.tokens
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = Size.touch),
        enabled = enabled,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, t.borderStrong),
        contentPadding = ButtonPadding,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = t.text),
    ) { ButtonContent(text, icon) }
}

/** Ação discreta, só texto. */
@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, danger: Boolean = false) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = Size.touch),
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.textButtonColors(contentColor = if (danger) Familia.tokens.danger else Familia.tokens.text),
    ) { ButtonContent(text, icon) }
}

/** Menor que o padrão do Material, para dois botões com ícone caberem lado a lado em telas estreitas. */
private val ButtonPadding = PaddingValues(horizontal = Space.l, vertical = Space.s)

@Composable
private fun ButtonContent(text: String, icon: ImageVector?) {
    if (icon != null) Icon(icon, null, Modifier.padding(end = Space.s).size(Size.icon))
    Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Chip de filtro ou escolha curta: pílula; ativo = fundo leve, texto e contorno no destaque. */
@Composable
fun AppFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
) {
    val t = Familia.tokens
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        modifier = modifier,
        leadingIcon = leading,
        shape = CircleShape,
        colors =
            FilterChipDefaults.filterChipColors(
                labelColor = t.text,
                iconColor = t.text2,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        border =
            FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = t.border,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
                borderWidth = 1.dp,
                selectedBorderWidth = 1.dp,
            ),
    )
}

enum class NoticeKind { INFO, WARNING, DANGER }

/** Aviso na própria tela: fundo da cor do status a 12%, ícone, frase curta e, se preciso, o que fazer. */
@Composable
fun InlineNotice(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    kind: NoticeKind = NoticeKind.INFO,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val t = Familia.tokens
    val color =
        when (kind) {
            NoticeKind.INFO -> t.accent
            NoticeKind.WARNING -> t.warning
            NoticeKind.DANGER -> t.danger
        }
    Row(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(color.copy(alpha = 0.12f))
            .padding(Space.l),
    ) {
        LineIcon(if (kind == NoticeKind.INFO) AppIcons.Info else AppIcons.TriangleAlert, null, tint = color)
        Column(Modifier.padding(start = Space.m)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium, color = t.text)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = if (title != null) t.text2 else t.text)
            // O botão de texto tem folga interna: recua para a palavra alinhar com o aviso.
            if (actions != null) {
                Row(Modifier.offset(x = -Space.m), horizontalArrangement = Arrangement.spacedBy(Space.s)) { actions() }
            }
        }
    }
}

/** Tela sem conteúdo: o que é e o que fazer. */
@Composable
fun EmptyState(title: String, text: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.xxl)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Familia.tokens.text2, modifier = Modifier.padding(top = Space.xs))
        if (action != null) Column(Modifier.padding(top = Space.l)) { action() }
    }
}

/** Janela da família: título, conteúdo e no máximo duas ações. */
@Composable
fun AppDialog(
    title: String,
    onDismiss: () -> Unit,
    confirm: String,
    onConfirm: () -> Unit,
    dismiss: String? = "Cancelar",
    confirmEnabled: Boolean = true,
    danger: Boolean = false,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = content,
        confirmButton = { PrimaryButton(confirm, onConfirm, enabled = confirmEnabled, danger = danger) },
        dismissButton = dismiss?.let { { QuietButton(it, onDismiss) } },
    )
}
