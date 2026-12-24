@file:OptIn(ExperimentalMaterial3Api::class, FlowPreview::class, ExperimentalLayoutApi::class)

package com.snowflakes.notes.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import br.luan.familia.AppDialog
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppTopBar
import br.luan.familia.ChoiceRow
import br.luan.familia.Familia
import br.luan.familia.IconAction
import br.luan.familia.LineIcon
import br.luan.familia.PrimaryButton
import br.luan.familia.QuietButton
import br.luan.familia.SecondaryButton
import br.luan.familia.Space
import br.luan.familia.ThinDivider
import com.snowflakes.notes.app
import com.snowflakes.notes.data.ChatScope
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.Moments
import com.snowflakes.notes.recording.RecordingManager
import com.snowflakes.notes.ui.components.ChatPanel
import com.snowflakes.notes.ui.components.MarkdownText
import com.snowflakes.notes.ui.components.copyText
import com.snowflakes.notes.ui.components.formatDateTime
import com.snowflakes.notes.ui.components.meetingAsMarkdown
import com.snowflakes.notes.ui.components.meetingRecipes
import com.snowflakes.notes.ui.components.readClipboard
import com.snowflakes.notes.ui.components.sendToClaudeApp
import com.snowflakes.notes.ui.components.shareText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MeetingScreen(meetingId: Long, onBack: () -> Unit, startRecording: Boolean = false) {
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
    val full = settings?.mode?.isFull == true
    val ultra = settings?.mode?.isUltra == true
    val language = settings?.language ?: "pt-BR"
    val permissions =
        buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }
    val permissionLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            if (result[Manifest.permission.RECORD_AUDIO] == true) {
                RecordingManager.start(context, meetingId, language)
            } else {
                Toast.makeText(context, "Sem acesso ao microfone não dá para transcrever.", Toast.LENGTH_LONG).show()
            }
        }

    fun toggleRecording() {
        if (isThisRecording) {
            RecordingManager.stop(context)
            return
        }
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        if (granted) {
            RecordingManager.start(context, meetingId, language)
        } else {
            permissionLauncher.launch(permissions.toTypedArray())
        }
    }

    LaunchedEffect(recording.error) {
        recording.error?.let { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
    }

    // No Zen, o botão da tela inicial já começa a transcrever, uma única vez por nota.
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(settings == null) {
        if (startRecording && !started && settings != null) {
            started = true
            if (!recording.isRecording) toggleRecording()
        }
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }
    // O chat só existe no Pro.
    // No Zen só existe o texto transcrito, sem abas.
    val shownTab =
        when {
            ultra -> 1
            full -> tab
            else -> tab.coerceAtMost(1)
        }
    var menuOpen by remember { mutableStateOf(false) }
    var shareDialog by remember { mutableStateOf(false) }
    var folderDialog by remember { mutableStateOf(false) }
    var attendeesDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(if (ultra) "Transcrição" else "Nota", onBack = onBack) {
                IconAction(AppIcons.Share2, "Compartilhar", {
                    val m = meeting
                    if (ultra && m != null) {
                        val current = m.copy(title = title, myNotes = myNotes)
                        shareText(context, current.title, meetingAsMarkdown(current, includeTranscript = true))
                    } else {
                        shareDialog = true
                    }
                })
                if (full) {
                    IconAction(AppIcons.Copy, "Copiar", {
                        meeting?.let { copyText(context, meetingAsMarkdown(it.copy(title = title, myNotes = myNotes), false)) }
                    })
                    Box {
                        IconAction(AppIcons.EllipsisVertical, "Mais opções", { menuOpen = true })
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(text = { Text("Mover para pasta") }, onClick = {
                                menuOpen = false
                                folderDialog = true
                            })
                            DropdownMenuItem(text = { Text("Participantes") }, onClick = {
                                menuOpen = false
                                attendeesDialog = true
                            })
                            DropdownMenuItem(text = { Text("Excluir nota") }, onClick = {
                                menuOpen = false
                                deleteDialog = true
                            })
                        }
                    }
                } else {
                    IconAction(AppIcons.Trash2, "Excluir nota", { deleteDialog = true })
                }
            }
        },
        bottomBar = {
            RecordingBar(
                recording = isThisRecording,
                otherRecording = recording.isRecording && !isThisRecording,
                partial = if (isThisRecording) recording.partial else "",
                marks = remember(meeting?.transcript) { Moments.count(meeting?.transcript.orEmpty()) },
                onMark = { RecordingManager.mark(context) },
                onToggle = { toggleRecording() },
            )
        },
    ) { padding ->
        val m = meeting
        Column(Modifier.fillMaxSize().padding(padding)) {
            TextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Título", style = MaterialTheme.typography.headlineSmall) },
                textStyle = MaterialTheme.typography.headlineSmall,
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = Space.s),
                colors =
                    TextFieldDefaults.colors(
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
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = Space.screen),
                )
            }
            if (!ultra) {
                Row(
                    Modifier.padding(horizontal = Space.screen, vertical = Space.s),
                    horizontalArrangement = Arrangement.spacedBy(Space.s),
                ) {
                    AppFilterChip(shownTab == 0, "Notas", { tab = 0 })
                    AppFilterChip(shownTab == 1, "Transcrição", { tab = 1 })
                    if (full) AppFilterChip(shownTab == 2, "Chat", { tab = 2 })
                }
            }
            when {
                m == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                shownTab == 0 -> NotesTab(m, full, myNotes, onNotesChange = { myNotes = it })
                shownTab == 1 -> TranscriptTab(m, if (isThisRecording) recording.partial else "")
                else ->
                    ChatPanel(
                        scope = ChatScope.MEETING,
                        scopeId = meetingId,
                        recipes = meetingRecipes,
                        emptyHint = "Pergunte sobre esta reunião: decisões, quem falou o quê, próximos passos. Ou use um atalho.",
                    )
            }
        }
    }

    val m = meeting
    if (shareDialog && m != null) {
        val current = m.copy(title = title, myNotes = myNotes)

        fun share(withTranscript: Boolean) {
            shareDialog = false
            shareText(context, current.title, meetingAsMarkdown(current, includeTranscript = withTranscript))
        }
        AppDialog("Compartilhar", { shareDialog = false }, "Só as notas", { share(false) }, dismiss = null) {
            Column {
                Text("Envie para Slack, Notion, e-mail ou qualquer app instalado.")
                SecondaryButton("Notas e transcrição", { share(true) }, Modifier.fillMaxWidth().padding(top = Space.l))
            }
        }
    }
    if (folderDialog && m != null) {
        val folders by repo.folders.collectAsState(initial = emptyList())

        fun move(folderId: Long?) {
            app.appScope.launch { repo.moveToFolder(meetingId, folderId) }
            folderDialog = false
        }
        AppDialog("Mover para pasta", { folderDialog = false }, "Fechar", { folderDialog = false }, dismiss = null) {
            Column {
                ChoiceRow("Sem pasta", m.folderId == null, { move(null) }, inset = 0.dp)
                folders.forEach { f -> ChoiceRow(f.name, m.folderId == f.id, { move(f.id) }, inset = 0.dp) }
                if (folders.isEmpty()) Text("No Pro, a tela inicial tem o botão Criar pasta.")
            }
        }
    }
    if (attendeesDialog && m != null) {
        var value by remember { mutableStateOf(m.attendees) }
        AppDialog("Participantes", { attendeesDialog = false }, "Salvar", {
            app.appScope.launch { repo.setAttendees(meetingId, value.trim()) }
            attendeesDialog = false
        }) {
            OutlinedTextField(value = value, onValueChange = { value = it }, placeholder = { Text("Ana, Bruno, Carla") })
        }
    }
    if (deleteDialog && m != null) {
        AppDialog("Excluir esta nota?", { deleteDialog = false }, "Excluir", {
            deleteDialog = false
            if (isThisRecording) RecordingManager.stop(context)
            app.appScope.launch {
                repo.clearChat(ChatScope.MEETING, meetingId)
                repo.deleteMeeting(m)
            }
            onBack()
        }, danger = true) { Text("As notas, a transcrição e o chat serão apagados, sem como desfazer.") }
    }
}

/** Barra de baixo: o que está sendo ouvido e o botão de transcrever ou parar. */
@Composable
internal fun RecordingBar(
    recording: Boolean,
    otherRecording: Boolean,
    partial: String,
    marks: Int,
    onMark: () -> Unit,
    onToggle: () -> Unit,
) {
    Column(Modifier.background(Familia.tokens.bg)) {
        ThinDivider()
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = Space.screen, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                when {
                    recording && partial.isNotBlank() -> partial
                    recording -> "Ouvindo… o áudio não é guardado."
                    otherRecording -> "Outra nota está sendo transcrita."
                    else -> "Toque para transcrever pelo microfone"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Familia.tokens.text2,
                maxLines = 2,
                modifier = Modifier.weight(1f).padding(end = Space.m),
            )
            if (recording) {
                IconAction(
                    AppIcons.Flag,
                    if (marks == 0) "Marcar momento importante" else "Marcar momento importante ($marks até agora)",
                    onMark,
                )
                SecondaryButton("Parar", onToggle, icon = AppIcons.Square)
            } else {
                PrimaryButton("Transcrever", onToggle, icon = AppIcons.Mic)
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
    // Fora do Pro o caminho é um só: enviar para o app Claude, com o modelo Geral.
    val hasKey = full && !settings?.apiKey.isNullOrBlank()
    val busy = meeting.id in enhancing

    var showAi by rememberSaveable(meeting.id) { mutableStateOf(true) }
    var editingAi by remember { mutableStateOf(false) }
    var aiDraft by remember { mutableStateOf("") }
    var templateMenu by remember { mutableStateOf(false) }
    var chosenTemplateId by rememberSaveable(meeting.id) { mutableStateOf(meeting.templateId) }
    val selectedTemplate =
        if (full) {
            templates.firstOrNull { it.id == chosenTemplateId } ?: templates.firstOrNull()
        } else {
            templates.firstOrNull { it.builtIn && it.name == "Geral" } ?: templates.firstOrNull()
        }

    fun generate(templateId: Long) {
        app.appScope.launch {
            try {
                repo.enhance(meeting.id, templateId)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, e.message ?: "Não foi possível gerar as notas.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun sendToClaude() {
        val template = selectedTemplate ?: return
        app.appScope.launch {
            val prompt = repo.enhancePromptForSharing(meeting.id, template.id) ?: return@launch
            withContext(Dispatchers.Main) { sendToClaudeApp(context, prompt) }
        }
    }

    fun pasteFromClaude() {
        val text = readClipboard(context)
        if (text == null) {
            Toast
                .makeText(
                    context,
                    "A área de transferência está vazia. Copie a resposta no app Claude primeiro.",
                    Toast.LENGTH_LONG,
                ).show()
            return
        }
        app.appScope.launch { repo.setEnhancedNotes(meeting.id, text) }
        showAi = true
        editingAi = false
    }

    val hasAi = meeting.enhancedNotes.isNotBlank()
    val hasMaterial = myNotes.isNotBlank() || meeting.transcript.isNotBlank()
    Column(Modifier.fillMaxSize()) {
        if (hasAi || full) {
            Row(
                Modifier.fillMaxWidth().padding(start = Space.screen, end = Space.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                if (hasAi) {
                    AppFilterChip(showAi, "Da IA", {
                        showAi = true
                        editingAi = false
                    })
                    AppFilterChip(!showAi, "Minhas", { showAi = false })
                }
                Box(Modifier.weight(1f))
                if (full) {
                    Box {
                        QuietButton(selectedTemplate?.name ?: "Modelo", { templateMenu = true }, icon = AppIcons.ChevronDown)
                        DropdownMenu(expanded = templateMenu, onDismissRequest = { templateMenu = false }) {
                            templates.forEach { t ->
                                DropdownMenuItem(
                                    text = { Text(t.name) },
                                    trailingIcon = {
                                        if (t.id ==
                                            selectedTemplate?.id
                                        ) {
                                            LineIcon(AppIcons.Check, "Selecionado", tint = Familia.tokens.accent)
                                        }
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
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                busy ->
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                        Text("Juntando suas notas com a transcrição…", Modifier.padding(top = 12.dp))
                    }
                hasAi && showAi && editingAi ->
                    TextField(
                        value = aiDraft,
                        onValueChange = { aiDraft = it },
                        modifier = Modifier.fillMaxSize().padding(horizontal = Space.s),
                        colors = transparentFieldColors(),
                    )
                hasAi && showAi ->
                    MarkdownText(
                        meeting.enhancedNotes,
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = Space.screen, vertical = Space.l),
                    )
                else ->
                    TextField(
                        value = myNotes,
                        onValueChange = onNotesChange,
                        modifier = Modifier.fillMaxSize().padding(horizontal = Space.s),
                        placeholder = {
                            Text(
                                if (hasKey) {
                                    "Escreva notas soltas durante a reunião. Depois, a IA junta tudo com a transcrição."
                                } else {
                                    "Escreva notas soltas durante a reunião. Depois, toque em Enviar para o Claude: " +
                                        "o app Claude recebe suas notas, a transcrição e o modelo de nota. Copie a resposta e " +
                                        "toque em Colar resposta para salvar aqui."
                                },
                            )
                        },
                        colors = transparentFieldColors(),
                    )
            }
        }

        if (!busy) {
            val canSend = selectedTemplate != null && hasMaterial
            FlowRow(
                Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s),
                horizontalArrangement = Arrangement.spacedBy(Space.s, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                if (hasAi && showAi && editingAi) {
                    QuietButton("Cancelar", { editingAi = false })
                    SecondaryButton("Salvar", {
                        app.appScope.launch { repo.setEnhancedNotes(meeting.id, aiDraft) }
                        editingAi = false
                    })
                } else {
                    if (hasAi && showAi) {
                        QuietButton("Editar", {
                            aiDraft = meeting.enhancedNotes
                            editingAi = true
                        })
                    }
                    QuietButton("Colar resposta", { pasteFromClaude() }, icon = AppIcons.ClipboardPaste)
                    SecondaryButton("Enviar para o Claude", { sendToClaude() }, icon = AppIcons.Send, enabled = canSend)
                    if (hasKey) {
                        SecondaryButton(if (hasAi) "Gerar de novo" else "Gerar notas", {
                            selectedTemplate?.let { generate(it.id) }
                            showAi = true
                        }, icon = AppIcons.Sparkles, enabled = canSend)
                    }
                }
            }
        }
    }
}

@Composable
private fun transparentFieldColors() =
    TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
    )

/** A transcrição, com os momentos marcados em destaque e, em volta deles, o que foi dito em negrito. */
@Composable
private fun Transcript(transcript: String) {
    val accent = Familia.tokens.accent
    val text =
        remember(transcript, accent) {
            buildAnnotatedString {
                Moments.lines(transcript).forEachIndexed { i, line ->
                    if (i > 0) append('\n')
                    val style =
                        when {
                            line.mark -> SpanStyle(color = accent, fontWeight = FontWeight.Medium)
                            line.near -> SpanStyle(fontWeight = FontWeight.Medium)
                            else -> SpanStyle()
                        }
                    withStyle(style) { append(line.text) }
                }
            }
        }
    Text(text, style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun TranscriptTab(meeting: Meeting, partial: String) {
    val scroll = rememberScrollState()
    LaunchedEffect(meeting.transcript.length, partial) { scroll.animateScrollTo(scroll.maxValue) }
    Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = Space.screen, vertical = Space.l)) {
        if (meeting.transcript.isBlank() && partial.isBlank()) {
            Text(
                "Nenhuma transcrição ainda. Toque em Transcrever e deixe o celular perto de quem fala " +
                    "(em chamadas, use o viva-voz). A transcrição usa o reconhecimento de voz do Android " +
                    "e o áudio nunca é guardado.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            SelectionContainer { Transcript(meeting.transcript) }
            if (partial.isNotBlank()) {
                Text(partial, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
