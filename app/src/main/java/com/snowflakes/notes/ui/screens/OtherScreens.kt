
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.luan.familia.AppDialog
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.AppRow
import br.luan.familia.AppTopBar
import br.luan.familia.BottomActions
import br.luan.familia.EmptyState
import br.luan.familia.IconAction
import br.luan.familia.PrimaryButton
import br.luan.familia.QuietButton
import br.luan.familia.Space
import br.luan.familia.ThinDivider
import com.snowflakes.notes.app
import com.snowflakes.notes.data.ChatScope
import com.snowflakes.notes.data.Folder
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.NoteTemplate
import com.snowflakes.notes.ui.components.ChatPanel
import com.snowflakes.notes.ui.components.MeetingRow
import com.snowflakes.notes.ui.components.multiRecipes
import kotlinx.coroutines.launch

// ---------- Busca ----------

/** O trecho da nota em volta de [query]; nulo se ela não estiver no texto. */
internal fun snippet(m: Meeting, query: String): String? {
    val q = query.trim()
    if (q.isEmpty()) return null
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
    Scaffold(topBar = { AppTopBar("Perguntar às reuniões", onBack = onBack) }) { padding ->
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
        topBar = { AppTopBar("Pastas", onBack = onBack) },
        bottomBar = { BottomActions { PrimaryButton("Nova pasta", { creating = true }, Modifier.weight(1f), AppIcons.Plus) } },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            if (folders.isEmpty()) {
                item {
                    EmptyState(
                        "Nenhuma pasta ainda",
                        "Agrupe reuniões por projeto, cliente ou time. Cada pasta tem um chat sobre as reuniões dela.",
                    )
                }
            }
            items(folders, key = { it.id }) { f ->
                AppRow(f.name, Modifier.clickable { openFolder(f.id) }, icon = AppIcons.Folder) {
                    IconAction(AppIcons.Pencil, "Renomear ${f.name}", { editing = f })
                    IconAction(AppIcons.Trash2, "Excluir ${f.name}", { deleting = f })
                }
                ThinDivider(Modifier.padding(horizontal = Space.screen))
            }
        }
    }

    if (creating || editing != null) {
        NameDialog(
            title = if (creating) "Nova pasta" else "Renomear pasta",
            initial = editing?.name ?: "",
            onDismiss = {
                creating = false
                editing = null
            },
            onSave = { name ->
                val target = editing
                app.appScope.launch { if (target == null) repo.createFolder(name) else repo.renameFolder(target, name) }
                creating = false
                editing = null
            },
        )
    }
    deleting?.let { f ->
        AppDialog("Excluir \"${f.name}\"?", { deleting = null }, "Excluir", {
            app.appScope.launch { repo.deleteFolder(f) }
            deleting = null
        }, danger = true) { Text("As reuniões continuam salvas, só saem da pasta.") }
    }
}

@Composable
private fun NameDialog(title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf(initial) }
    AppDialog(title, onDismiss, "Salvar", { onSave(name) }, confirmEnabled = name.isNotBlank()) {
        OutlinedTextField(value = name, onValueChange = { name = it }, singleLine = true, label = { Text("Nome") })
    }
}

@Composable
fun FolderScreen(folderId: Long, onBack: () -> Unit, openMeeting: (Long) -> Unit) {
    val repo = LocalContext.current.app.repository
    val folder by remember(folderId) { repo.folder(folderId) }.collectAsState(initial = null)
    val meetings by remember(folderId) { repo.meetingsInFolder(folderId) }.collectAsState(initial = emptyList())
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(topBar = { AppTopBar(folder?.name ?: "Pasta", onBack = onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                AppFilterChip(tab == 0, "Reuniões (${meetings.size})", { tab = 0 })
                AppFilterChip(tab == 1, "Chat da pasta", { tab = 1 })
            }
            if (tab == 0) {
                LazyColumn(Modifier.fillMaxSize()) {
                    if (meetings.isEmpty()) {
                        item { EmptyState("Pasta vazia", "Abra uma nota e use \"Mover para pasta\".") }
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
        topBar = { AppTopBar("Modelos de nota", onBack = onBack) },
        bottomBar = {
            BottomActions {
                PrimaryButton("Novo modelo", { editing = NoteTemplate(name = "", instructions = "") }, Modifier.weight(1f), AppIcons.Plus)
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding)) {
            item {
                Text(
                    "Os modelos dizem à IA como organizar as notas de cada tipo de reunião. Edite os prontos ou crie os seus.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = Space.screen, vertical = Space.l),
                )
            }
            items(templates, key = { it.id }) { t ->
                Column(Modifier.fillMaxWidth().clickable { editing = t }.padding(horizontal = Space.screen, vertical = Space.l)) {
                    Text(t.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        t.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ThinDivider(Modifier.padding(horizontal = Space.screen))
            }
        }
    }

    editing?.let { t ->
        var name by remember(t) { mutableStateOf(t.name) }
        var instructions by remember(t) { mutableStateOf(t.instructions) }
        AppDialog(
            if (t.id == 0L) "Novo modelo" else "Editar modelo",
            { editing = null },
            "Salvar",
            {
                app.appScope.launch { repo.saveTemplate(t.copy(name = name.trim(), instructions = instructions.trim())) }
                editing = null
            },
            confirmEnabled = name.isNotBlank() && instructions.isNotBlank(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true)
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instruções e seções") },
                    modifier = Modifier.heightIn(min = 160.dp),
                )
                if (t.id != 0L) {
                    QuietButton("Excluir modelo", {
                        app.appScope.launch { repo.deleteTemplate(t) }
                        editing = null
                    }, icon = AppIcons.Trash2, danger = true)
                }
            }
        }
    }
}
