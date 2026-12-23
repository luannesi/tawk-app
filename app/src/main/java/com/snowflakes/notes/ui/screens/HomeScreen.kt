package com.snowflakes.notes.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppRow
import br.luan.familia.AppTopBar
import br.luan.familia.BottomActions
import br.luan.familia.EmptyState
import br.luan.familia.Familia
import br.luan.familia.FilterRow
import br.luan.familia.IconAction
import br.luan.familia.LineIcon
import br.luan.familia.PrimaryButton
import br.luan.familia.QuietButton
import br.luan.familia.SecondaryButton
import br.luan.familia.SectionLabel
import br.luan.familia.SettingsNote
import br.luan.familia.Space
import br.luan.familia.ZenFocus
import br.luan.familia.ZenHome
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.CalendarEvent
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
    openSearch: () -> Unit,
    openAsk: () -> Unit,
    openFolders: () -> Unit,
    openFolder: (Long) -> Unit,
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
    val calendarPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasCalendar = it }
    LaunchedEffect(hasCalendar, mode) { if (mode.isFull) events = app.calendar.upcoming() }

    val newNote: () -> Unit = { scope.launch { openMeeting(repo.createMeeting()) } }
    val recordNow: () -> Unit = { scope.launch { record(repo.createMeeting()) } }

    // No Zen, a lista é uma segunda tela, aberta pelo link.
    var all by rememberSaveable { mutableStateOf(false) }
    val zen = mode.isUltra
    BackHandler(zen && all) { all = false }
    if (zen && !all) {
        ZenNotes(meetings, openMeeting, recordNow, openSettings) { all = true }
        return
    }

    Scaffold(
        topBar = {
            AppTopBar(if (zen) "Notas" else "Tawk", onBack = if (zen) ({ all = false }) else null) {
                if (mode.isFull) IconAction(AppIcons.Sparkles, "Perguntar às reuniões", openAsk)
                if (!zen) IconAction(AppIcons.Settings, "Ajustes", openSettings)
            }
        },
        bottomBar = {
            if (!zen) {
                BottomActions {
                    SecondaryButton("Nova nota", newNote, Modifier.weight(1f), AppIcons.Plus)
                    PrimaryButton("Gravar", recordNow, Modifier.weight(1f), AppIcons.Mic)
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (!zen) SearchEntry(openSearch)
            if (mode.isFull) FolderChips(folders, openFolders, openFolder)
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = Space.xl)) {
                if (mode.isFull) {
                    item { SectionLabel("Próximas reuniões") }
                    if (!hasCalendar) {
                        item {
                            AppRow("Conectar o calendário", summary = "Para começar as notas com um toque") {
                                QuietButton("Conectar", { calendarPermission.launch(Manifest.permission.READ_CALENDAR) })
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
                item { SectionLabel("Suas notas") }
                if (meetings.isEmpty()) {
                    item { EmptyState("Nenhuma nota ainda", "Toque em Gravar durante uma conversa, e o texto aparece aqui.") }
                }
                items(meetings, key = { it.id }) { m -> MeetingRow(m) { openMeeting(m.id) } }
            }
        }
    }
}

/** Zen: a última nota e um botão que já começa a transcrever. */
@Composable
private fun ZenNotes(meetings: List<Meeting>, open: (Long) -> Unit, record: () -> Unit, openSettings: () -> Unit, openAll: () -> Unit) {
    val last = meetings.firstOrNull()
    ZenHome(
        onSettings = openSettings,
        link = if (meetings.size > 1) "Ver as ${meetings.size} notas" else null,
        onLink = openAll,
        action = { PrimaryButton("Gravar e transcrever", record, Modifier.fillMaxWidth(), AppIcons.Mic) },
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

/** Parece o campo de busca dos outros apps e abre a tela de busca, que procura também dentro das notas. */
@Composable
private fun SearchEntry(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Space.screen)
            .clip(MaterialTheme.shapes.small)
            .border(1.dp, Familia.tokens.borderStrong, MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = Space.l),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LineIcon(AppIcons.Search, null)
        Text("Buscar", Modifier.padding(start = Space.l), Familia.tokens.text2, style = MaterialTheme.typography.bodyLarge)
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

@Composable
private fun FolderChips(folders: List<Folder>, openFolders: () -> Unit, openFolder: (Long) -> Unit) {
    FilterRow {
        folders.forEach { f -> AppFilterChip(false, f.name, { openFolder(f.id) }, leading = { LineIcon(AppIcons.Folder, null) }) }
        val label = if (folders.isEmpty()) "Criar pasta" else "Pastas"
        AppFilterChip(false, label, openFolders, leading = { LineIcon(if (folders.isEmpty()) AppIcons.Plus else AppIcons.Settings, null) })
    }
}
