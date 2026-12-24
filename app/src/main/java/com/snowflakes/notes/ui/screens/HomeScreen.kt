package com.snowflakes.notes.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppRow
import br.luan.familia.EmptyState
import br.luan.familia.HomeAction
import br.luan.familia.IconAction
import br.luan.familia.LineIcon
import br.luan.familia.ListPage
import br.luan.familia.MainScreen
import br.luan.familia.QuietButton
import br.luan.familia.SectionLabel
import br.luan.familia.SettingsNote
import br.luan.familia.Space
import br.luan.familia.ZenFocus
import br.luan.familia.ZenHome
import br.luan.familia.dayLabel
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.CalendarEvent
import com.snowflakes.notes.calendar.MeetingReminder
import com.snowflakes.notes.data.Folder
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.formatDateTime
import com.snowflakes.notes.ui.components.formatTime
import com.snowflakes.notes.ui.components.preview
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    openMeeting: (Long) -> Unit,
    record: (Long) -> Unit,
    openAsk: () -> Unit,
    openFolders: () -> Unit,
    openSettings: () -> Unit,
) {
    val app = LocalContext.current.app
    val repo = app.repository
    val scope = rememberCoroutineScope()
    val meetings by repo.meetings.collectAsState(initial = emptyList())
    val folders by repo.folders.collectAsState(initial = emptyList())
    val settings by repo.settings.settings.collectAsState(initial = null)
    // Até ler o modo salvo, nada é desenhado, para a tela não trocar de cara na abertura.
    val mode = settings?.mode ?: return

    var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    var hasCalendar by remember { mutableStateOf(app.calendar.hasPermission()) }
    val calendarPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            hasCalendar = app.calendar.hasPermission()
            scope.launch { MeetingReminder.reschedule(app) }
        }
    LaunchedEffect(hasCalendar, mode) { if (mode.isFull) events = app.calendar.upcoming() }

    val newNote: () -> Unit = { scope.launch { openMeeting(repo.createMeeting()) } }
    val recordNow: () -> Unit = { scope.launch { record(repo.createMeeting()) } }

    // No Zen, a lista é uma segunda tela, aberta pelo link.
    var all by rememberSaveable { mutableStateOf(false) }
    val zen = mode.isUltra
    val gravar = HomeAction("Gravar", AppIcons.Mic, onClick = recordNow)

    if (zen) {
        if (all) {
            ListPage("Notas", { all = false }) { LazyColumn(Modifier.weight(1f)) { notes(meetings, "", openMeeting) } }
        } else {
            ZenNotes(meetings, openMeeting, gravar, openSettings) { all = true }
        }
        return
    }

    var term by rememberSaveable { mutableStateOf("") }
    var folder by rememberSaveable { mutableStateOf<Long?>(null) }
    // A pasta pode ter sido excluída enquanto estava escolhida.
    val chosen = folder.takeIf { id -> mode.isFull && folders.any { it.id == id } }
    val found by remember(term) { if (term.isBlank()) repo.meetings else repo.search(term) }.collectAsState(initial = meetings)
    val visible = found.filter { chosen == null || it.folderId == chosen }

    MainScreen(
        title = "Tawk",
        mode = mode,
        onSettings = openSettings,
        term = term,
        onSearch = { term = it },
        primary = gravar,
        secondary = HomeAction("Nova nota", AppIcons.Plus, onClick = newNote),
        actions = { IconAction(AppIcons.Sparkles, "Perguntar às reuniões", openAsk) },
        filters = { FolderChips(folders, chosen, openFolders) { folder = it } },
    ) {
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(bottom = Space.xl)) {
            if (mode.isFull && term.isBlank() && chosen == null) {
                item { SectionLabel("Próximas reuniões") }
                if (!hasCalendar) {
                    item {
                        AppRow("Conectar o calendário", summary = "Para avisar na hora de cada reunião e gravar com um toque") {
                            QuietButton("Conectar", { calendarPermission.launch(MeetingReminder.permissions.toTypedArray()) })
                        }
                    }
                } else if (events.isEmpty()) {
                    item { SettingsNote("Nada nas próximas 24 horas") }
                }
                items(events, key = { "e${it.id}-${it.start}" }) { event ->
                    EventRow(event) {
                        scope.launch {
                            openMeeting(repo.meetingForEvent(event.id, event.title, event.attendees.joinToString(", "), event.start))
                        }
                    }
                }
            }
            when {
                visible.isNotEmpty() -> notes(visible, term, openMeeting)
                meetings.isEmpty() ->
                    item { EmptyState("Nenhuma nota ainda", "Toque em Gravar durante uma conversa, e o texto aparece aqui.") }
                term.isNotBlank() -> item { EmptyState("Nada encontrado", "Tente outra palavra ou o nome de um participante.") }
                else -> item { EmptyState("Pasta vazia", "Abra uma nota e use Mover para pasta no menu.") }
            }
        }
    }
}

/** Notas agrupadas por dia. Na busca, mostra o trecho em que a palavra aparece. */
private fun LazyListScope.notes(meetings: List<Meeting>, term: String, open: (Long) -> Unit) {
    meetings.groupBy { dayLabel(it.createdAt) }.forEach { (day, group) ->
        item("d$day") { SectionLabel(day) }
        items(group, key = { it.id }) { m -> MeetingRow(m, hourOnly = true, found = snippet(m, term)) { open(m.id) } }
    }
}

/** Zen: a última nota e um botão que já começa a transcrever. */
@Composable
private fun ZenNotes(meetings: List<Meeting>, open: (Long) -> Unit, record: HomeAction, openSettings: () -> Unit, openAll: () -> Unit) {
    val last = meetings.firstOrNull()
    ZenHome(
        onSettings = openSettings,
        link = if (meetings.size > 1) "Ver as ${meetings.size} notas" else null,
        onLink = openAll,
        action = record,
    ) {
        if (last == null) {
            ZenFocus("Toque e fale", support = "O texto aparece aqui, pronto para compartilhar.")
        } else {
            ZenFocus(
                last.title.ifBlank { last.preview() ?: "Sem título" },
                label = "Última nota",
                support = formatDateTime(last.startedAt ?: last.createdAt),
                onClick = { open(last.id) },
            )
        }
    }
}

@Composable
private fun EventRow(event: CalendarEvent, onOpen: () -> Unit) {
    val now = event.start <= System.currentTimeMillis()
    val summary =
        buildString {
            append("${formatTime(event.start)}–${formatTime(event.end)}")
            if (now) append(" · agora")
            if (event.attendees.isNotEmpty()) append(" · ${event.attendees.size} participantes")
        }
    AppRow(event.title, Modifier.clickable(onClickLabel = "Abrir notas", onClick = onOpen), summary, AppIcons.Calendar) {
        LineIcon(AppIcons.ChevronRight, null)
    }
}

/** Pastas como filtro. O último botão leva à tela que cria e organiza. */
@Composable
private fun FolderChips(folders: List<Folder>, chosen: Long?, openFolders: () -> Unit, choose: (Long?) -> Unit) {
    AppFilterChip(chosen == null, "Todas", { choose(null) })
    folders.forEach { f -> AppFilterChip(chosen == f.id, f.name, { choose(f.id) }) }
    AppFilterChip(false, if (folders.isEmpty()) "Criar pasta" else "Pastas", openFolders, leading = { LineIcon(AppIcons.Folder, null) })
}
