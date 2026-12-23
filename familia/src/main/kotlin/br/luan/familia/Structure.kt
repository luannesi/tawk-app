package br.luan.familia

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * O esqueleto da tela inicial em cada modo, igual em todos os apps (docs/adr/familia/0004):
 *
 * Zen      ZenHome: só a engrenagem no topo, uma coisa em foco no meio e a ação principal no fim.
 *          O link abre a lista em uma ListPage.
 * Minimal  MainScreen: nome, busca, lista e dois botões no fim.
 * Pro      MainScreen: o mesmo, com até duas ações no topo e filtros abaixo da busca.
 *
 * Sem abas e sem menu lateral. Um app não monta a tela inicial por conta própria: preenche estes espaços.
 */

/** Botão do fim da tela. [quiet] tira o destaque, para desfazer o que a ação principal fez, como desligar. */
class HomeAction(val label: String, val icon: ImageVector, val quiet: Boolean = false, val onClick: () -> Unit)

/**
 * Tela inicial dos modos Minimal e Pro. [actions] e [filters] só aparecem no Pro.
 * [selection] troca o topo enquanto há itens selecionados; [entry] troca os botões por um campo de digitação.
 */
@Composable
fun MainScreen(
    title: String,
    mode: AppMode,
    onSettings: () -> Unit,
    term: String,
    onSearch: (String) -> Unit,
    primary: HomeAction,
    secondary: HomeAction,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    filters: @Composable RowScope.() -> Unit = {},
    notice: (@Composable () -> Unit)? = null,
    selection: (@Composable () -> Unit)? = null,
    entry: (@Composable () -> Unit)? = null,
    snackbar: SnackbarHostState? = null,
    settingsLabel: String = "Ajustes",
    searchLabel: String = "Buscar",
    clearLabel: String = "Limpar a busca",
    content: @Composable ColumnScope.() -> Unit,
) {
    Scaffold(
        modifier = modifier,
        containerColor = Familia.tokens.bg,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { if (snackbar != null) SnackbarHost(snackbar) },
        topBar = {
            if (selection != null) {
                selection()
            } else {
                AppTopBar(title) {
                    if (mode.isFull) actions()
                    IconAction(AppIcons.Settings, settingsLabel, onSettings)
                }
            }
        },
        bottomBar = {
            when {
                entry != null -> Box(Modifier.imePadding().navigationBarsPadding().padding(horizontal = Space.screen)) { entry() }
                selection == null ->
                    BottomActions {
                        SecondaryButton(secondary.label, secondary.onClick, Modifier.weight(1f), secondary.icon)
                        HomeButton(primary, Modifier.weight(1f))
                    }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (notice != null) notice()
            SearchField(term, onSearch, placeholder = searchLabel, clearLabel = clearLabel)
            if (mode.isFull) FilterRow(content = filters)
            content()
        }
    }
}

/** A ação principal, no Zen com a largura toda e nos outros modos à direita. */
@Composable
fun HomeButton(action: HomeAction, modifier: Modifier = Modifier) {
    if (action.quiet) {
        SecondaryButton(action.label, action.onClick, modifier, action.icon)
    } else {
        PrimaryButton(action.label, action.onClick, modifier, action.icon)
    }
}

/** A lista que o Zen guarda atrás do link. */
@Composable
fun ListPage(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backLabel: String = "Voltar",
    snackbar: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    BackHandler(onBack = onBack)
    Scaffold(
        modifier = modifier,
        containerColor = Familia.tokens.bg,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { if (snackbar != null) SnackbarHost(snackbar, Modifier.navigationBarsPadding()) },
        topBar = { AppTopBar(title, onBack = onBack, backLabel = backLabel) },
    ) { padding -> Column(Modifier.fillMaxSize().padding(padding), content = content) }
}

/** Tela inicial do modo Zen. [action] é a mesma ação principal dos outros modos; [link] abre a lista. */
@Composable
fun ZenHome(
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    settingsLabel: String = "Ajustes",
    notice: (@Composable () -> Unit)? = null,
    link: String? = null,
    onLink: () -> Unit = {},
    action: HomeAction,
    entry: (@Composable () -> Unit)? = null,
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
                if (entry != null) entry() else HomeButton(action, Modifier.fillMaxWidth())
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
fun SearchField(
    term: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Buscar",
    clearLabel: String = "Limpar a busca",
) {
    OutlinedTextField(
        value = term,
        onValueChange = onChange,
        modifier = modifier.fillMaxWidth().padding(horizontal = Space.screen),
        placeholder = { Text(placeholder) },
        leadingIcon = { LineIcon(AppIcons.Search, null) },
        trailingIcon = if (term.isEmpty()) null else ({ IconAction(AppIcons.X, clearLabel, { onChange("") }) }),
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

/** Dia que separa os grupos de uma lista: Hoje, Ontem ou a data. */
fun dayLabel(millis: Long, now: Long = System.currentTimeMillis()): String {
    val f = SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("pt-BR"))
    return when (val d = f.format(Date(millis))) {
        f.format(Date(now)) -> "Hoje"
        f.format(Date(now - 86_400_000)) -> "Ontem"
        else -> d
    }
}
