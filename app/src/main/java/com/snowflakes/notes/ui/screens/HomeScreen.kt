@file:OptIn(ExperimentalMaterial3Api::class)

package com.snowflakes.notes.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.CalendarEvent
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.formatTime
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    openMeeting: (Long) -> Unit,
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

    var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    var hasCalendar by remember { mutableStateOf(app.calendar.hasPermission()) }
    var refresh by remember { mutableIntStateOf(0) }
    val calendarPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCalendar = it
        refresh++
    }
    LaunchedEffect(hasCalendar, refresh) { events = app.calendar.upcoming() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Snowflakes") },
                actions = {
                    IconButton(onClick = openSearch) { Icon(Icons.Default.Search, "Buscar") }
                    IconButton(onClick = openAsk) { Icon(Icons.Default.AutoAwesome, "Perguntar às reuniões") }
                    IconButton(onClick = openSettings) { Icon(Icons.Default.Settings, "Configurações") }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { scope.launch { openMeeting(repo.createMeeting()) } },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Nova nota") },
            )
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            if (settings != null && settings?.apiKey.isNullOrBlank()) {
                item {
                    Card(Modifier.fillMaxWidth().padding(16.dp).clickable(onClick = openSettings)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("IA pelo app Claude", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Sem chave de API, as notas e perguntas vão para o app Claude e usam o seu plano. " +
                                    "Se tiver uma chave da API, adicione em Configurações para gerar tudo aqui dentro.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            item { SectionTitle("Próximas reuniões") }
            if (!hasCalendar) {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "Conecte o calendário para ver as reuniões e começar as notas com um toque.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        FilledTonalButton(onClick = { calendarPermission.launch(Manifest.permission.READ_CALENDAR) }) {
                            Icon(Icons.Default.CalendarMonth, null)
                            Text(" Conectar")
                        }
                    }
                }
            } else if (events.isEmpty()) {
                item {
                    Text(
                        "Nada nas próximas 24 horas.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            } else {
                items(events, key = { "e${it.id}-${it.start}" }) { e ->
                    val now = System.currentTimeMillis()
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    buildString {
                                        append("${formatTime(e.start)}–${formatTime(e.end)}")
                                        if (e.start <= now) append(" · agora")
                                        if (e.attendees.isNotEmpty()) append(" · ${e.attendees.size} participantes")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    openMeeting(repo.meetingForEvent(e.id, e.title, e.attendees.joinToString(", "), e.start))
                                }
                            }) { Text("Notas") }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Pastas", Modifier.weight(1f))
                    TextButton(onClick = openFolders, modifier = Modifier.padding(end = 8.dp)) { Text("Gerenciar") }
                }
            }
            item {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (folders.isEmpty()) {
                        AssistChip(onClick = openFolders, label = { Text("Criar pasta") }, leadingIcon = { Icon(Icons.Default.Add, null) })
                    }
                    folders.forEach { f ->
                        AssistChip(
                            onClick = { openFolder(f.id) },
                            label = { Text(f.name) },
                            leadingIcon = { Icon(Icons.Default.Folder, null) },
                        )
                    }
                }
            }

            item { SectionTitle("Reuniões") }
            if (meetings.isEmpty()) {
                item {
                    Text(
                        "Nenhuma nota ainda. Toque em \"Nova nota\" e comece a transcrever.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            items(meetings, key = { it.id }) { m -> MeetingRow(m) { openMeeting(m.id) } }
            item { androidx.compose.foundation.layout.Spacer(Modifier.padding(40.dp)) }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
    )
}
