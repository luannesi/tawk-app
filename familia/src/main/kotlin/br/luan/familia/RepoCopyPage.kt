package br.luan.familia

import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.DateFormat
import java.util.Date

/** O resumo da cópia para a linha dos Ajustes. */
val CopyState.summary: String
    get() =
        when {
            !connected -> "Desligada"
            error.isNotEmpty() -> "Com problema. Toque para ver"
            !on -> "Pausada"
            else -> "Ligada, em $repo"
        }

/**
 * Tela da cópia no GitHub, igual nos apps que a têm. [what] diz o que é copiado; [name] é o nome sugerido para o
 * repositório; [copyNow] e [restore] rodam fora da tela principal, e [restore] devolve a frase do resultado.
 */
@Composable
fun RepoCopyPage(
    copy: RepoCopy,
    name: String,
    what: String,
    onBack: () -> Unit,
    copyNow: () -> Unit,
    restore: (() -> String)? = null,
) {
    val state by copy.state.collectAsState()
    SettingsPage(onBack, title = "Cópia no GitHub") {
        if (state.connected) Connected(copy, state, what, copyNow, restore) else Setup(copy, name, what)
    }
}

@Composable
private fun Setup(copy: RepoCopy, name: String, what: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var repo by rememberSaveable { mutableStateOf("") }
    // A chave não entra no estado salvo pelo sistema.
    var key by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    fun open(address: String) = context.startActivity(Intent(Intent.ACTION_VIEW, address.toUri()))

    SettingsNote("$what São três passos, uma vez só.")
    SectionLabel("1. Criar o repositório")
    ActionRow(
        "Abrir o GitHub",
        { open("https://github.com/new?name=$name&visibility=private") },
        summary = "Deixe marcado como privado. Se já criou o $name, pule",
        icon = AppIcons.ExternalLink,
    )
    SectionLabel("2. Criar a chave")
    ActionRow(
        "Abrir o GitHub",
        { open("https://github.com/settings/personal-access-tokens/new?name=$name&contents=write") },
        summary = "Em Repository access, escolha só esse repositório. Em Permissions, Contents: Read and write",
        icon = AppIcons.ExternalLink,
    )
    SectionLabel("3. Preencher aqui")
    Field(repo, { repo = it }, "Repositório", "seu-usuario/$name")
    Field(key, { key = it }, "Chave de acesso", "github_pat_…", secret = true)
    problem?.let { InlineNotice(it, Modifier.padding(horizontal = Space.screen, vertical = Space.s), kind = NoticeKind.WARNING) }
    PrimaryButton(
        if (busy) "Conferindo…" else "Conferir e ligar",
        {
            busy = true
            problem = null
            scope.launch {
                problem =
                    withContext(Dispatchers.IO) {
                        try {
                            copy.connectTo(repo.trim(), key.trim())
                            null
                        } catch (e: RepoBlocked) {
                            e.message + "."
                        } catch (_: IOException) {
                            "Sem conexão com o GitHub. Tente de novo."
                        }
                    }
                busy = false
            }
        },
        Modifier.padding(horizontal = Space.screen, vertical = Space.m),
        enabled = !busy,
    )
    SettingsNote("A chave fica só neste celular. Não a envie a ninguém.")
}

@Composable
private fun Connected(copy: RepoCopy, state: CopyState, what: String, copyNow: () -> Unit, restore: (() -> String)?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var leaving by remember { mutableStateOf(false) }
    var restoring by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }
    val inset = Modifier.padding(horizontal = Space.screen, vertical = Space.s)

    SettingsNote(what)
    when {
        state.running -> InlineNotice("Copiando…", inset)
        state.error.isNotEmpty() -> InlineNotice(state.error + ".", inset, kind = NoticeKind.WARNING)
        state.lastOk > 0 -> {
            val time = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(state.lastOk))
            InlineNotice("Em dia. Última cópia em $time.", inset)
        }
        else -> InlineNotice("A primeira cópia começa em alguns segundos, quando houver rede.", inset)
    }
    result?.let { InlineNotice(it, inset) }
    SwitchRow("Copiar sozinho", state.on, copy::turn, summary = "Pouco depois de cada mudança")
    SwitchRow("Só no Wi-Fi", state.wifiOnly, copy::wifiOnly)
    ActionRow("Copiar agora", {
        if (!state.running) scope.launch(Dispatchers.IO) { copyNow() }
    }, icon = AppIcons.RefreshCw)
    ActionRow("Ver no GitHub", {
        context.startActivity(Intent(Intent.ACTION_VIEW, "https://github.com/${state.repo}".toUri()))
    }, summary = state.repo, icon = AppIcons.ExternalLink)
    if (restore != null) {
        ActionRow(
            if (restoring) "Restaurando…" else "Restaurar",
            {
                if (!restoring) {
                    restoring = true
                    scope.launch {
                        result =
                            withContext(Dispatchers.IO) {
                                try {
                                    restore()
                                } catch (e: RepoBlocked) {
                                    e.message + "."
                                } catch (_: IOException) {
                                    "Sem conexão com o GitHub. Tente de novo."
                                }
                            }
                        restoring = false
                    }
                }
            },
            summary = "Traz de volta o que está no repositório e falta neste celular",
            icon = AppIcons.Cloud,
        )
    }
    ActionRow("Desconectar", { leaving = true }, icon = AppIcons.Trash2)
    SettingsNote("O que você excluir aqui sai do repositório na próxima cópia, mas o histórico do GitHub guarda as versões antigas.")

    if (leaving) {
        AppDialog("Desconectar?", { leaving = false }, "Desconectar", {
            leaving = false
            copy.disconnect()
        }, danger = true) { Text("A chave é apagada deste celular. O que já foi copiado continua no repositório.") }
    }
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, label: String, example: String, secret: Boolean = false) =
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        placeholder = { Text(example) },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions =
            KeyboardOptions(
                autoCorrectEnabled = false,
                keyboardType = if (secret) KeyboardType.Password else KeyboardType.Uri,
            ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.screen, vertical = Space.s),
    )
