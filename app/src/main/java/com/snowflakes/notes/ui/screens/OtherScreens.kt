@file:OptIn(ExperimentalMaterial3Api::class)

package com.snowflakes.notes.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.snowflakes.notes.app
import com.snowflakes.notes.data.AppMode
import com.snowflakes.notes.data.ChatScope
import com.snowflakes.notes.data.Folder
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.NoteTemplate
import com.snowflakes.notes.data.Settings
import com.snowflakes.notes.ui.components.ChatPanel
import com.snowflakes.notes.ui.components.ChoiceRow
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.multiRecipes
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
private fun BackTopBar(title: String, onBack: () -> Unit, actions: @Composable () -> Unit = {}) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Voltar") } },
        actions = { actions() },
        colors = com.snowflakes.notes.ui.components.appTopBarColors(),
    )
}

// ---------- Busca ----------

@Composable
fun SearchScreen(onBack: () -> Unit, openMeeting: (Long) -> Unit) {
    val repo = LocalContext.current.app.repository
    var query by rememberSaveable { mutableStateOf("") }
    val results by remember(query) {
        if (query.isBlank()) flowOf(emptyList<Meeting>()) else repo.search(query)
    }.collectAsState(initial = emptyList())
    val recent by repo.meetings.collectAsState(initial = emptyList())

    Scaffold(topBar = { BackTopBar("Buscar", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Título, notas, transcrição, participantes…") },
                singleLine = true,
            )
            if (query.isNotBlank() && results.isEmpty()) {
                Text(
                    "Nada encontrado para \"${query.trim()}\". Tente outra palavra ou o nome de um participante.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            LazyColumn {
                if (query.isBlank()) {
                    item { com.snowflakes.notes.ui.components.SectionLabel("Recentes") }
                    items(recent.take(8), key = { "r${it.id}" }) { m -> MeetingRow(m) { openMeeting(m.id) } }
                }
                items(results, key = { it.id }) { m ->
                    MeetingRow(m) { openMeeting(m.id) }
                    snippet(m, query)?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun snippet(m: Meeting, query: String): String? {
    val q = query.trim()
    listOf(m.enhancedNotes, m.myNotes, m.transcript).forEach { text ->
        val i = text.indexOf(q, ignoreCase = true)
        if (i >= 0) {
            val start = (i - 50).coerceAtLeast(0)
            val end = (i + q.length + 70).coerceAtMost(text.length)
            return (if (start > 0) "…" else "") + text.substring(start, end).replace('\n', ' ') +
                if (end < text.length) "…" else ""
        }
    }
    return null
}

// ---------- Perguntar a todas as reuniões ----------

@Composable
fun AskScreen(onBack: () -> Unit) {
    Scaffold(topBar = { BackTopBar("Perguntar às reuniões", onBack) }) { padding ->
        ChatPanel(
            scope = ChatScope.ALL,
            scopeId = 0,
            recipes = multiRecipes,
            emptyHint = "Pergunte sobre todas as suas reuniões ao mesmo tempo. Ex.: \"O que o cliente X pediu nas últimas conversas?\"",
            modifier = Modifier.padding(padding),
        )
    }
}

// ---------- Pastas ----------

@Composable
fun FoldersScreen(onBack: () -> Unit, openFolder: (Long) -> Unit) {
    val app = LocalContext.current.app
    val repo = app.repository
    val folders by repo.folders.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<Folder?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Folder?>(null) }

    Scaffold(
        topBar = { BackTopBar("Pastas", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { creating = true }, shape = androidx.compose.foundation.shape.CircleShape, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) { Icon(Icons.Outlined.Add, "Nova pasta") }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            if (folders.isEmpty()) {
                item {
                    Text(
                        "Use pastas para agrupar reuniões por projeto, cliente ou time. Cada pasta tem um chat sobre todas as reuniões dela.",
                        Modifier.padding(16.dp),
                    )
                }
            }
            items(folders, key = { it.id }) { f ->
                Row(
                    Modifier.fillMaxWidth().clickable { openFolder(f.id) }.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Folder, null)
                    Text(f.name, Modifier.weight(1f).padding(start = 12.dp), style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { editing = f }) { Icon(Icons.Outlined.Edit, "Renomear") }
                    IconButton(onClick = { deleting = f }) { Icon(Icons.Outlined.Delete, "Excluir") }
                }
                HorizontalDivider()
            }
        }
    }

    if (creating || editing != null) {
        NameDialog(
            title = if (creating) "Nova pasta" else "Renomear pasta",
            initial = editing?.name ?: "",
            onDismiss = { creating = false; editing = null },
            onSave = { name ->
                val target = editing
                app.appScope.launch { if (target == null) repo.createFolder(name) else repo.renameFolder(target, name) }
                creating = false
                editing = null
            },
        )
    }
    deleting?.let { f ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Excluir \"${f.name}\"?") },
            text = { Text("As reuniões continuam salvas, só saem da pasta.") },
            confirmButton = {
                TextButton(onClick = { app.appScope.launch { repo.deleteFolder(f) }; deleting = null }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, placeholder = { Text("Nome") }) },
        confirmButton = { TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
fun FolderScreen(folderId: Long, onBack: () -> Unit, openMeeting: (Long) -> Unit) {
    val repo = LocalContext.current.app.repository
    val folder by remember(folderId) { repo.folder(folderId) }.collectAsState(initial = null)
    val meetings by remember(folderId) { repo.meetingsInFolder(folderId) }.collectAsState(initial = emptyList())
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(topBar = { BackTopBar(folder?.name ?: "Pasta", onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Reuniões (${meetings.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Chat da pasta") })
            }
            if (tab == 0) {
                LazyColumn(Modifier.fillMaxSize()) {
                    if (meetings.isEmpty()) {
                        item { Text("Nenhuma reunião aqui. Abra uma nota e use \"Mover para pasta\".", Modifier.padding(16.dp)) }
                    }
                    items(meetings, key = { it.id }) { m -> MeetingRow(m) { openMeeting(m.id) } }
                }
            } else {
                ChatPanel(
                    scope = ChatScope.FOLDER,
                    scopeId = folderId,
                    recipes = multiRecipes,
                    emptyHint = "Pergunte sobre todas as reuniões desta pasta de uma vez.",
                )
            }
        }
    }
}

// ---------- Templates ----------

@Composable
fun TemplatesScreen(onBack: () -> Unit) {
    val app = LocalContext.current.app
    val repo = app.repository
    val templates by repo.templates.collectAsState(initial = emptyList())
    var editing by remember { mutableStateOf<NoteTemplate?>(null) }

    Scaffold(
        topBar = { BackTopBar("Templates", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { editing = NoteTemplate(name = "", instructions = "") }, shape = androidx.compose.foundation.shape.CircleShape, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary) {
                Icon(Icons.Outlined.Add, "Novo template")
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item {
                Text(
                    "Templates dizem à IA como organizar as notas de cada tipo de reunião. Edite os prontos ou crie os seus.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(16.dp),
                )
            }
            items(templates, key = { it.id }) { t ->
                Column(Modifier.fillMaxWidth().clickable { editing = t }.padding(16.dp)) {
                    Text(t.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        t.instructions,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider()
            }
        }
    }

    editing?.let { t ->
        var name by remember(t) { mutableStateOf(t.name) }
        var instructions by remember(t) { mutableStateOf(t.instructions) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(if (t.id == 0L) "Novo template" else "Editar template") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true)
                    OutlinedTextField(
                        value = instructions,
                        onValueChange = { instructions = it },
                        label = { Text("Instruções e seções") },
                        modifier = Modifier.heightIn(min = 160.dp),
                    )
                    if (t.id != 0L) {
                        TextButton(onClick = { app.appScope.launch { repo.deleteTemplate(t) }; editing = null }) {
                            Text("Excluir template", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        app.appScope.launch { repo.saveTemplate(t.copy(name = name.trim(), instructions = instructions.trim())) }
                        editing = null
                    },
                    enabled = name.isNotBlank() && instructions.isNotBlank(),
                ) { Text("Salvar") }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancelar") } },
        )
    }
}

// ---------- Configurações ----------

private val languages = listOf("pt-BR" to "Português (Brasil)", "pt-PT" to "Português (Portugal)", "en-US" to "English", "es-ES" to "Español")

@Composable
fun SettingsScreen(onBack: () -> Unit, openTemplates: () -> Unit) {
    val repo = LocalContext.current.app.repository
    val scope = rememberCoroutineScope()
    var apiKey by rememberSaveable { mutableStateOf("") }
    var userName by rememberSaveable { mutableStateOf("") }
    var language by rememberSaveable { mutableStateOf("pt-BR") }
    var saved by remember { mutableStateOf(false) }
    val stored by repo.settings.settings.collectAsState(initial = null)
    val mode = stored?.mode
    val full = mode == AppMode.FULL
    LaunchedEffect(Unit) {
        val s = repo.settings.current()
        apiKey = s.apiKey
        userName = s.userName
        language = s.language
    }

    Scaffold(topBar = { BackTopBar("Configurações", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Modo de uso", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Column {
                AppMode.entries.forEach { m ->
                    ChoiceRow(m.label, mode == m, m.summary, inset = 0.dp) { scope.launch { repo.settings.setMode(m) } }
                }
            }

            if (full) {
                Text("IA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it; saved = false },
                    label = { Text("Chave da API da Anthropic (opcional)") },
                    placeholder = { Text("sk-ant-…") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Opcional. Sem chave, o app manda notas, transcrição e perguntas para o app Claude, usando o seu plano. " +
                        "Com uma chave da API (console.anthropic.com, cobrada à parte do plano), as notas são geradas aqui dentro. " +
                        "A chave fica salva só neste aparelho.",
                    style = MaterialTheme.typography.bodySmall,
                )
                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it; saved = false },
                    label = { Text("Seu nome (aparece nas notas)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text("Idioma da transcrição", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                languages.take(2).forEach { (code, label) ->
                    com.snowflakes.notes.ui.components.AppFilterChip(selected = language == code, label = label, onClick = { language = code; saved = false })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                languages.drop(2).forEach { (code, label) ->
                    com.snowflakes.notes.ui.components.AppFilterChip(selected = language == code, label = label, onClick = { language = code; saved = false })
                }
            }

            Button(shape = MaterialTheme.shapes.small, onClick = {
                scope.launch {
                    repo.settings.save(Settings(apiKey = apiKey, language = language, userName = userName))
                    saved = true
                }
            }) { Text(if (saved) "Salvo" else "Salvar") }

            if (full) {
                HorizontalDivider()
                TextButton(onClick = openTemplates) { Text("Gerenciar templates de notas") }
            }

            HorizontalDivider()
            Text("Privacidade", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                "O áudio nunca é gravado em arquivo: só o texto da transcrição fica salvo, no próprio aparelho. " +
                    "Notas e transcrições só saem do celular quando você pede notas com IA, usa o chat ou compartilha.",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
