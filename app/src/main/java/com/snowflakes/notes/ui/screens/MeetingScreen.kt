@file:OptIn(ExperimentalMaterial3Api::class, FlowPreview::class, ExperimentalLayoutApi::class)

package com.snowflakes.notes.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.snowflakes.notes.app
import com.snowflakes.notes.data.AppMode
import com.snowflakes.notes.data.ChatScope
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.recording.RecordingManager
import com.snowflakes.notes.ui.components.ChatPanel
import com.snowflakes.notes.ui.components.ChoiceRow
import com.snowflakes.notes.ui.components.MarkdownText
import com.snowflakes.notes.ui.components.copyText
import com.snowflakes.notes.ui.components.formatDateTime
import com.snowflakes.notes.ui.components.meetingAsMarkdown
import com.snowflakes.notes.ui.components.meetingRecipes
import com.snowflakes.notes.ui.components.shareText
import com.snowflakes.notes.ui.components.readClipboard
import com.snowflakes.notes.ui.components.sendToClaudeApp
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun MeetingScreen(meetingId: Long, onBack: () -> Unit) {
    val context = LocalContext.current
    val app = context.app
    val repo = app.repository
    val meeting by remember(meetingId) { repo.meeting(meetingId) }.collectAsState(initial = null)
    val recording by RecordingManager.state.collectAsState()
    val settings by repo.settings.settings.collectAsState(initial = null)

    // Campos editáveis: carregados uma vez e salvos com atraso curto enquanto a pessoa digita.
    var loaded by remember { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var myNotes by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(meetingId) {
        val m = repo.getMeeting(meetingId)
        if (m != null) {
            title = m.title
            myNotes = m.myNotes
        }
        loaded = true
    }
    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        snapshotFlow { title }.drop(1).debounce(400).collect { repo.setTitle(meetingId, it) }
    }
    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        snapshotFlow { myNotes }.drop(1).debounce(400).collect { repo.setMyNotes(meetingId, it) }
    }

    DisposableEffect(meetingId) {
        onDispose {
            if (loaded) {
                val t = title
                val n = myNotes
                app.appScope.launch {
                    repo.setTitle(meetingId, t)
                    repo.setMyNotes(meetingId, n)
                }
            }
        }
    }

    val isThisRecording = recording.meetingId == meetingId
    val full = settings?.mode == AppMode.FULL
    val language = settings?.language ?: "pt-BR"
    val permissions = buildList {
        add(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result[Manifest.permission.RECORD_AUDIO] == true) RecordingManager.start(context, meetingId, language)
        else Toast.makeText(context, "Sem acesso ao microfone não dá para transcrever.", Toast.LENGTH_LONG).show()
    }
    fun toggleRecording() {
        if (isThisRecording) {
            RecordingManager.stop(context)
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) RecordingManager.start(context, meetingId, language)
        else permissionLauncher.launch(permissions.toTypedArray())
    }

    LaunchedEffect(recording.error) {
        recording.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    // O chat só existe no modo Completo.
    val shownTab = if (full) tab else tab.coerceAtMost(1)
    var menuOpen by remember { mutableStateOf(false) }
    var shareDialog by remember { mutableStateOf(false) }
    var folderDialog by remember { mutableStateOf(false) }
    var attendeesDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Voltar") }
                },
                title = {},
                colors = com.snowflakes.notes.ui.components.appTopBarColors(),
                actions = {
                    IconButton(onClick = { shareDialog = true }) { Icon(Icons.Outlined.Share, "Compartilhar") }
                    if (full) IconButton(onClick = {
                        meeting?.let { copyText(context, meetingAsMarkdown(it.copy(title = title, myNotes = myNotes), false)) }
                    }) { Icon(Icons.Outlined.ContentCopy, "Copiar") }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Outlined.MoreVert, "Mais") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            if (full) DropdownMenuItem(text = { Text("Mover para pasta") }, onClick = { menuOpen = false; folderDialog = true })
                            if (full) DropdownMenuItem(text = { Text("Participantes") }, onClick = { menuOpen = false; attendeesDialog = true })
                            DropdownMenuItem(text = { Text("Excluir nota") }, onClick = { menuOpen = false; deleteDialog = true })
                        }
                    }
                },
            )
        },
        bottomBar = {
            RecordingBar(
                recording = isThisRecording,
                otherRecording = recording.isRecording && !isThisRecording,
                partial = if (isThisRecording) recording.partial else "",
                onToggle = { toggleRecording() },
            )
        },
    ) { padding ->
        val m = meeting
        Column(Modifier.fillMaxSize().padding(padding)) {
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Título da reunião", style = MaterialTheme.typography.headlineSmall) },
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
            )
            if (m != null) {
                Text(
                    buildString {
                        append(formatDateTime(m.startedAt ?: m.createdAt))
                        if (m.attendees.isNotBlank()) append(" · ${m.attendees}")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            TabRow(selectedTabIndex = shownTab, modifier = Modifier.padding(top = 8.dp)) {
                Tab(selected = shownTab == 0, onClick = { tab = 0 }, text = { Text("Notas") })
                Tab(selected = shownTab == 1, onClick = { tab = 1 }, text = { Text("Transcrição") })
                if (full) Tab(selected = shownTab == 2, onClick = { tab = 2 }, text = { Text("Chat") })
            }
            when {
                m == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                shownTab == 0 -> NotesTab(m, full, myNotes, onNotesChange = { myNotes = it })
                shownTab == 1 -> TranscriptTab(m, if (isThisRecording) recording.partial else "")
                else -> ChatPanel(
                    scope = ChatScope.MEETING,
                    scopeId = meetingId,
                    recipes = meetingRecipes,
                    emptyHint = "Pergunte sobre esta reunião: decisões, quem falou o quê, próximos passos. Ou use um dos atalhos abaixo.",
                )
            }
        }
    }

    val m = meeting
    if (shareDialog && m != null) {
        val current = m.copy(title = title, myNotes = myNotes)
        AlertDialog(
            onDismissRequest = { shareDialog = false },
            title = { Text("Compartilhar") },
            text = { Text("Envie as notas para Slack, Notion, e-mail ou qualquer app instalado.") },
            confirmButton = {
                TextButton(onClick = {
                    shareDialog = false
                    shareText(context, current.title, meetingAsMarkdown(current, includeTranscript = false))
                }) { Text("Só as notas") }
            },
            dismissButton = {
                TextButton(onClick = {
                    shareDialog = false
                    shareText(context, current.title, meetingAsMarkdown(current, includeTranscript = true))
                }) { Text("Com transcrição") }
            },
        )
    }
    if (folderDialog && m != null) {
        val folders by repo.folders.collectAsState(initial = emptyList())
        AlertDialog(
            onDismissRequest = { folderDialog = false },
            title = { Text("Mover para pasta") },
            text = {
                Column {
                    ChoiceRow("Sem pasta", m.folderId == null) {
                        app.appScope.launch { repo.moveToFolder(meetingId, null) }; folderDialog = false
                    }
                    folders.forEach { f ->
                        ChoiceRow(f.name, m.folderId == f.id) {
                            app.appScope.launch { repo.moveToFolder(meetingId, f.id) }; folderDialog = false
                        }
                    }
                    if (folders.isEmpty()) Text("Crie pastas na tela inicial, em Pastas › Gerenciar.")
                }
            },
            confirmButton = { TextButton(onClick = { folderDialog = false }) { Text("Fechar") } },
        )
    }
    if (attendeesDialog && m != null) {
        var value by remember { mutableStateOf(m.attendees) }
        AlertDialog(
            onDismissRequest = { attendeesDialog = false },
            title = { Text("Participantes") },
            text = {
                OutlinedTextField(value = value, onValueChange = { value = it }, placeholder = { Text("Ana, Bruno, Carla") })
            },
            confirmButton = {
                TextButton(onClick = {
                    app.appScope.launch { repo.setAttendees(meetingId, value.trim()) }
                    attendeesDialog = false
                }) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { attendeesDialog = false }) { Text("Cancelar") } },
        )
    }
    if (deleteDialog && m != null) {
        AlertDialog(
            onDismissRequest = { deleteDialog = false },
            title = { Text("Excluir esta nota?") },
            text = { Text("As notas, a transcrição e o chat desta reunião serão apagados.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteDialog = false
                    if (isThisRecording) RecordingManager.stop(context)
                    app.appScope.launch {
                        repo.clearChat(ChatScope.MEETING, meetingId)
                        repo.deleteMeeting(m)
                    }
                    onBack()
                }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { deleteDialog = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun RecordingBar(recording: Boolean, otherRecording: Boolean, partial: String, onToggle: () -> Unit) {
    Column {
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).imePadding(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                when {
                    recording && partial.isNotBlank() -> partial
                    recording -> "Ouvindo… o áudio não é guardado."
                    otherRecording -> "Outra reunião está sendo transcrita."
                    else -> "Toque para transcrever pelo microfone."
                },
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                modifier = Modifier.weight(1f).padding(end = 12.dp),
            )
            Button(
                shape = MaterialTheme.shapes.small,
                onClick = onToggle,
                modifier = Modifier.heightIn(min = 44.dp),
                colors = if (recording) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                ) else ButtonDefaults.buttonColors(),
            ) {
                Icon(if (recording) Icons.Outlined.Stop else Icons.Outlined.Mic, null, Modifier.size(18.dp))
                Text(if (recording) " Parar" else " Transcrever")
            }
        }
    }
}

@Composable
private fun NotesTab(meeting: Meeting, full: Boolean, myNotes: String, onNotesChange: (String) -> Unit) {
    val context = LocalContext.current
    val app = context.app
    val repo = app.repository
    val templates by repo.templates.collectAsState(initial = emptyList())
    val enhancing by repo.enhancing.collectAsState()
    val settings by repo.settings.settings.collectAsState(initial = null)
    // No Minimalista o caminho é um só: enviar para o app Claude, com o template Geral.
    val hasKey = full && !settings?.apiKey.isNullOrBlank()
    val busy = meeting.id in enhancing

    var showAi by rememberSaveable(meeting.id) { mutableStateOf(true) }
    var editingAi by remember { mutableStateOf(false) }
    var aiDraft by remember { mutableStateOf("") }
    var templateMenu by remember { mutableStateOf(false) }
    var chosenTemplateId by rememberSaveable(meeting.id) { mutableStateOf(meeting.templateId) }
    val selectedTemplate = if (full) {
        templates.firstOrNull { it.id == chosenTemplateId } ?: templates.firstOrNull()
    } else {
        templates.firstOrNull { it.builtIn && it.name == "Geral" } ?: templates.firstOrNull()
    }

    fun generate(templateId: Long) {
        app.appScope.launch {
            try {
                repo.enhance(meeting.id, templateId)
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    Toast.makeText(context, e.message ?: "Não foi possível gerar as notas.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun sendToClaude() {
        val template = selectedTemplate ?: return
        app.appScope.launch {
            val prompt = repo.enhancePromptForSharing(meeting.id, template.id) ?: return@launch
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) { sendToClaudeApp(context, prompt) }
        }
    }

    fun pasteFromClaude() {
        val text = readClipboard(context)
        if (text == null) {
            Toast.makeText(context, "A área de transferência está vazia. Copie a resposta no app Claude primeiro.", Toast.LENGTH_LONG).show()
            return
        }
        app.appScope.launch { repo.setEnhancedNotes(meeting.id, text) }
        showAi = true
        editingAi = false
    }

    val hasAi = meeting.enhancedNotes.isNotBlank()
    val hasMaterial = myNotes.isNotBlank() || meeting.transcript.isNotBlank()
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (hasAi) {
                com.snowflakes.notes.ui.components.AppFilterChip(selected = showAi, label = "Notas da IA", onClick = { showAi = true; editingAi = false })
                com.snowflakes.notes.ui.components.AppFilterChip(selected = !showAi, label = "Minhas notas", onClick = { showAi = false })
            }
            Box(Modifier.weight(1f))
            if (full) Box {
                OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { templateMenu = true }) { Text(selectedTemplate?.name ?: "Template") }
                DropdownMenu(expanded = templateMenu, onDismissRequest = { templateMenu = false }) {
                    templates.forEach { t ->
                        DropdownMenuItem(
                            text = { Text(t.name) },
                            trailingIcon = {
                                if (t.id == selectedTemplate?.id) Icon(Icons.Outlined.Check, "Selecionado", tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                templateMenu = false
                                chosenTemplateId = t.id
                            },
                        )
                    }
                }
            }
        }
        HorizontalDivider()

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                busy -> Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                    Text("Juntando suas notas com a transcrição…", Modifier.padding(top = 12.dp))
                }
                hasAi && showAi && editingAi -> TextField(
                    value = aiDraft,
                    onValueChange = { aiDraft = it },
                    modifier = Modifier.fillMaxSize(),
                    colors = transparentFieldColors(),
                )
                hasAi && showAi -> MarkdownText(
                    meeting.enhancedNotes,
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                )
                else -> TextField(
                    value = myNotes,
                    onValueChange = onNotesChange,
                    modifier = Modifier.fillMaxSize(),
                    placeholder = {
                        Text(
                            if (hasKey) "Escreva notas soltas durante a reunião. Depois, a IA junta tudo com a transcrição."
                            else "Escreva notas soltas durante a reunião. Depois, toque em Enviar para o Claude: " +
                                "o app Claude recebe suas notas, a transcrição e o template. Copie a resposta e " +
                                "toque em Colar resposta para salvar aqui."
                        )
                    },
                    colors = transparentFieldColors(),
                )
            }
        }

        if (!busy) {
            FlowRow(
                Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (hasAi && showAi && editingAi) {
                    TextButton(onClick = { editingAi = false }) { Text("Cancelar") }
                    Button(shape = MaterialTheme.shapes.small, onClick = {
                        app.appScope.launch { repo.setEnhancedNotes(meeting.id, aiDraft) }
                        editingAi = false
                    }) { Text("Salvar") }
                } else {
                    if (hasAi && showAi) {
                        TextButton(onClick = { aiDraft = meeting.enhancedNotes; editingAi = true }) { Text("Editar") }
                    }
                    TextButton(onClick = { pasteFromClaude() }) {
                        Icon(Icons.Outlined.ContentPaste, null, Modifier.size(18.dp))
                        Text(" Colar resposta")
                    }
                    if (hasKey) {
                        OutlinedButton(shape = MaterialTheme.shapes.small, onClick = { sendToClaude() }, enabled = selectedTemplate != null && hasMaterial) {
                            Text("Enviar para o Claude")
                        }
                        FilledTonalButton(
                            shape = MaterialTheme.shapes.small,
                            onClick = { selectedTemplate?.let { generate(it.id); showAi = true } },
                            enabled = selectedTemplate != null && hasMaterial,
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(18.dp))
                            Text(if (hasAi) " Gerar de novo" else " Gerar notas")
                        }
                    } else {
                        FilledTonalButton(shape = MaterialTheme.shapes.small, onClick = { sendToClaude() }, enabled = selectedTemplate != null && hasMaterial) {
                            Icon(Icons.AutoMirrored.Outlined.Send, null, Modifier.size(18.dp))
                            Text(" Enviar para o Claude")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun transparentFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
)

@Composable
private fun TranscriptTab(meeting: Meeting, partial: String) {
    val scroll = rememberScrollState()
    LaunchedEffect(meeting.transcript.length, partial) { scroll.animateScrollTo(scroll.maxValue) }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(16.dp)) {
        if (meeting.transcript.isBlank() && partial.isBlank()) {
            Text(
                "Nenhuma transcrição ainda. Toque em Transcrever e deixe o celular perto de quem fala " +
                    "(em chamadas, use o viva-voz). A transcrição usa o reconhecimento de voz do Android " +
                    "e o áudio nunca é guardado.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            SelectionContainer { Text(meeting.transcript, style = MaterialTheme.typography.bodyMedium) }
            if (partial.isNotBlank()) {
                Text(partial, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
