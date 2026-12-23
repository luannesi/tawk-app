package com.snowflakes.notes.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.luan.familia.AppCard
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppRow
import br.luan.familia.AppTopBar
import br.luan.familia.EmptyState
import br.luan.familia.Familia
import br.luan.familia.IconAction
import br.luan.familia.LineIcon
import br.luan.familia.QuietButton
import br.luan.familia.SecondaryButton
import br.luan.familia.SectionLabel
import br.luan.familia.SettingsNote
import br.luan.familia.Space
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.CalendarEvent
import com.snowflakes.notes.data.Folder
import com.snowflakes.notes.ui.components.MainAction
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.formatTime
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

    Scaffold(
        topBar = {
            AppTopBar("Tawk") {
                if (!mode.isUltra) IconAction(AppIcons.Search, "Buscar", openSearch)
                IconAction(AppIcons.Settings, "Ajustes", openSettings)
            }
        },
        floatingActionButton = {
            if (mode.isUltra) {
                MainAction(AppIcons.Mic, "Gravar e transcrever") { scope.launch { record(repo.createMeeting()) } }
            } else {
                MainAction(AppIcons.Plus, "Nova nota") { scope.launch { openMeeting(repo.createMeeting()) } }
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 96.dp)) {
            if (mode.isFull) {
                item { AskCard(openAsk) }
                item { SectionLabel("Próximas reuniões") }
                if (!hasCalendar) {
                    item {
                        AppRow("Conectar o calendário", summary = "Para começar as notas com um toque") {
                            SecondaryButton("Conectar", { calendarPermission.launch(Manifest.permission.READ_CALENDAR) })
                        }
                    }
                } else if (events.isEmpty()) {
                    item { SettingsNote("Nada nas próximas 24 horas.") }
                }
                items(events, key = { "e${it.id}-${it.start}" }) { event ->
                    EventRow(event) {
                        scope.launch {
                            openMeeting(repo.meetingForEvent(event.id, event.title, event.attendees.joinToString(", "), event.start))
                        }
                    }
                }
                item { FolderChips(folders, openFolders, openFolder) }
            }

            item { SectionLabel(if (mode.isFull) "Reuniões" else "Suas notas") }
            if (meetings.isEmpty()) {
                item {
                    if (mode.isUltra) {
                        EmptyState("Nenhuma nota ainda", "Toque no microfone, fale, e o texto aparece aqui.")
                    } else {
                        EmptyState(
                            "Sua primeira nota começa aqui",
                            "Toque em + durante uma reunião, escreva o que achar importante e ligue a transcrição.",
                        )
                    }
                }
            }
            items(meetings, key = { it.id }) { m -> MeetingRow(m) { openMeeting(m.id) } }
        }
    }
}

@Composable
private fun AskCard(onClick: () -> Unit) {
    AppCard(Modifier.padding(horizontal = Space.screen, vertical = Space.s), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LineIcon(AppIcons.Sparkles, null)
            Column(Modifier.weight(1f).padding(horizontal = Space.m)) {
                Text("Perguntar às reuniões", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Decisões, pendências e temas de todas as notas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Familia.tokens.text2,
                )
            }
            LineIcon(AppIcons.ChevronRight, null)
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

@Composable
private fun FolderChips(folders: List<Folder>, openFolders: () -> Unit, openFolder: (Long) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            SectionLabel("Pastas", Modifier.weight(1f))
            QuietButton("Gerenciar", openFolders, Modifier.padding(end = Space.m))
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Space.screen),
            horizontalArrangement = Arrangement.spacedBy(Space.s),
        ) {
            if (folders.isEmpty()) AppFilterChip(false, "Criar pasta", openFolders, leading = { LineIcon(AppIcons.Plus, null) })
            folders.forEach { f ->
                AppFilterChip(false, f.name, { openFolder(f.id) }, leading = { LineIcon(AppIcons.Folder, null) })
            }
        }
    }
}
