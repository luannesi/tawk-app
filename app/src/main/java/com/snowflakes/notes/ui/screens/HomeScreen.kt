@file:OptIn(ExperimentalMaterial3Api::class)

package com.snowflakes.notes.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.snowflakes.notes.data.AppMode
import com.snowflakes.notes.ui.components.AppCard
import com.snowflakes.notes.ui.components.LineIcon
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.SectionLabel
import com.snowflakes.notes.ui.components.appTopBarColors
import com.snowflakes.notes.ui.components.formatTime
import com.snowflakes.notes.ui.theme.AppTheme
import com.snowflakes.notes.ui.theme.Space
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
    val t = AppTheme.tokens
    val scope = rememberCoroutineScope()
    val meetings by repo.meetings.collectAsState(initial = emptyList())
    val folders by repo.folders.collectAsState(initial = emptyList())

    val settings by repo.settings.settings.collectAsState(initial = null)
    // Até ler o modo salvo, nada é desenhado, para a tela não trocar de cara na abertura.
    val mode = settings?.mode ?: return
    val full = mode == AppMode.FULL

    var events by remember { mutableStateOf<List<CalendarEvent>>(emptyList()) }
    var hasCalendar by remember { mutableStateOf(app.calendar.hasPermission()) }
    var refresh by remember { mutableIntStateOf(0) }
    val calendarPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasCalendar = it
        refresh++
    }
    LaunchedEffect(hasCalendar, refresh, full) { if (full) events = app.calendar.upcoming() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Snowflakes", style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = openSearch) { LineIcon(Icons.Outlined.Search, "Buscar") }
                    IconButton(onClick = openSettings) { LineIcon(Icons.Outlined.Settings, "Configurações") }
                },
                colors = appTopBarColors(),
            )
        },
        floatingActionButton = {
            // Ação principal da tela, na zona do polegar.
            FloatingActionButton(
                onClick = { scope.launch { openMeeting(repo.createMeeting()) } },
                shape = CircleShape,
                containerColor = t.accent,
                contentColor = t.onAccent,
                elevation = FloatingActionButtonDefaults.elevation(6.dp, 6.dp, 6.dp, 6.dp),
            ) { Icon(Icons.Outlined.Add, "Nova nota") }
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            if (full) {
                item {
                    AppCard(Modifier.padding(horizontal = Space.l, vertical = Space.s), onClick = openAsk) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LineIcon(Icons.Outlined.AutoAwesome, null)
                            Spacer(Modifier.width(Space.m))
                            Column(Modifier.weight(1f)) {
                                Text("Perguntar às reuniões", style = MaterialTheme.typography.titleMedium)
                                Text("Decisões, pendências e temas de todas as notas", style = MaterialTheme.typography.bodySmall, color = t.text2)
                            }
                            LineIcon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
                        }
                    }
                }

                item { SectionLabel("Próximas reuniões") }
                if (!hasCalendar) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = Space.l),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "Conecte o calendário para começar as notas com um toque.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.text2,
                                modifier = Modifier.weight(1f).padding(end = Space.m),
                            )
                            OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { calendarPermission.launch(Manifest.permission.READ_CALENDAR) }) {
                                Text("Conectar")
                            }
                        }
                    }
                } else if (events.isEmpty()) {
                    item {
                        Text(
                            "Nada nas próximas 24 horas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.text2,
                            modifier = Modifier.padding(horizontal = Space.l),
                        )
                    }
                } else {
                    items(events, key = { "e${it.id}-${it.start}" }) { e ->
                        val now = System.currentTimeMillis()
                        Row(
                            Modifier.fillMaxWidth().padding(start = Space.l, end = Space.s, top = Space.xs, bottom = Space.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(e.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    buildString {
                                        append("${formatTime(e.start)}–${formatTime(e.end)}")
                                        if (e.start <= now) append(" · agora")
                                        if (e.attendees.isNotEmpty()) append(" · ${e.attendees.size} participantes")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (e.start <= now) t.accent else t.text2,
                                )
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    openMeeting(repo.meetingForEvent(e.id, e.title, e.attendees.joinToString(", "), e.start))
                                }
                            }) { Text("Abrir notas") }
                        }
                    }
                }

                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        SectionLabel("Pastas", Modifier.weight(1f))
                        TextButton(onClick = openFolders, modifier = Modifier.padding(end = Space.s)) { Text("Gerenciar") }
                    }
                }
                item {
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Space.l),
                        horizontalArrangement = Arrangement.spacedBy(Space.s),
                    ) {
                        val chipColors = AssistChipDefaults.assistChipColors(labelColor = t.text, leadingIconContentColor = t.text2)
                        if (folders.isEmpty()) {
                            AssistChip(
                                onClick = openFolders,
                                label = { Text("Criar pasta") },
                                leadingIcon = { Icon(Icons.Outlined.Add, null, Modifier.width(18.dp)) },
                                shape = CircleShape,
                                colors = chipColors,
                            )
                        }
                        folders.forEach { f ->
                            AssistChip(
                                onClick = { openFolder(f.id) },
                                label = { Text(f.name) },
                                leadingIcon = { Icon(Icons.Outlined.Folder, null, Modifier.width(18.dp)) },
                                shape = CircleShape,
                                colors = chipColors,
                            )
                        }
                    }
                }
            }

            item { SectionLabel(if (full) "Reuniões" else "Suas notas") }
            if (meetings.isEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = Space.l, vertical = Space.s)) {
                        Text("Sua primeira nota começa aqui", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(Space.xs))
                        Text(
                            "Toque em + durante uma reunião, escreva o que achar importante e ligue a transcrição.",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.text2,
                        )
                    }
                }
            }
            items(meetings, key = { it.id }) { m -> MeetingRow(m) { openMeeting(m.id) } }
        }
    }
}
