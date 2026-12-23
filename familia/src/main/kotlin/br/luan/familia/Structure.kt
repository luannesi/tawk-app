package br.luan.familia

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/*
 * O esqueleto da tela inicial em cada modo, igual em todos os apps (docs/adr/familia/0004):
 *
 * Zen      só a engrenagem no topo, uma coisa em foco no meio e a ação no fim. Sem nome, busca ou lista.
 * Minimal  nome, busca, lista e a ação no fim.
 * Pro      o Minimal com filtros abaixo da busca, mais ações no topo e uma segunda ação no fim.
 */

/** Tela inicial do modo Zen. [link] leva ao que não cabe na tela, como "Ver as 12 coletas". */
@Composable
fun ZenHome(
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    settingsLabel: String = "Ajustes",
    notice: (@Composable () -> Unit)? = null,
    link: String? = null,
    onLink: () -> Unit = {},
    action: @Composable ColumnScope.() -> Unit,
    focus: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier.fillMaxSize(), color = Familia.tokens.bg) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(end = Space.m), Arrangement.End, Alignment.CenterVertically) {
                IconAction(AppIcons.Settings, settingsLabel, onSettings)
            }
            if (notice != null) Box(Modifier.padding(horizontal = Space.screen)) { notice() }
            Column(Modifier.weight(1f).fillMaxWidth(), Arrangement.Center, content = focus)
            Column(
                Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = Space.screen)
                    .padding(bottom = Space.xl),
                Arrangement.spacedBy(Space.s),
                Alignment.CenterHorizontally,
            ) {
                if (link != null) QuietButton(link, onLink)
                action()
            }
        }
    }
}

/** O que está em foco no Zen: rótulo pequeno, o assunto em destaque e uma linha de apoio. */
@Composable
fun ZenFocus(
    title: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    support: String? = null,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(horizontal = Space.screen, vertical = Space.l),
        Arrangement.spacedBy(Space.s),
    ) {
        if (label != null) Text(label, style = MaterialTheme.typography.bodyMedium, color = Familia.tokens.text2)
        Text(
            title,
            // Número ou frase curta no maior tamanho; título longo, no seguinte.
            style = if (title.length <= 8) MaterialTheme.typography.displayMedium.tabular() else MaterialTheme.typography.headlineMedium,
            color = if (highlight) Familia.tokens.accent else Familia.tokens.text,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
        if (support != null) Text(support, style = MaterialTheme.typography.bodyLarge, color = Familia.tokens.text2)
    }
}

/** Botões fixos no fim da tela, na zona do polegar. O primário fica sempre à direita. */
@Composable
fun BottomActions(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = Space.screen, vertical = Space.l),
        Arrangement.spacedBy(Space.l),
        Alignment.CenterVertically,
        content,
    )
}

/** Busca, logo abaixo do topo. */
@Composable
fun SearchField(term: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "Buscar") {
    OutlinedTextField(
        value = term,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen),
        placeholder = { Text(placeholder) },
        leadingIcon = { LineIcon(AppIcons.Search, null) },
        trailingIcon = if (term.isEmpty()) null else ({ IconAction(AppIcons.X, "Limpar a busca", { onChange("") }) }),
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    )
}

/** Filtros do modo Pro, abaixo da busca, em uma linha que rola para o lado. */
@Composable
fun FilterRow(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Space.screen, vertical = Space.xs),
        Arrangement.spacedBy(Space.s),
        content = content,
    )
}
