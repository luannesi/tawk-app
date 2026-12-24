package com.snowflakes.notes.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.compose.LifecycleResumeEffect
import br.luan.familia.ActionRow
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.ModeSection
import br.luan.familia.SectionLabel
import br.luan.familia.SettingsNote
import br.luan.familia.SettingsPage
import br.luan.familia.Space
import br.luan.familia.SwitchRow
import br.luan.familia.ThemeSection
import br.luan.familia.summary
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.MeetingReminder
import com.snowflakes.notes.data.summary
import kotlinx.coroutines.launch

private val languages =
    listOf("pt-BR" to "Português (Brasil)", "pt-PT" to "Português (Portugal)", "en-US" to "English", "es-ES" to "Español")

/** Cada escolha é salva na hora. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, openTemplates: () -> Unit, openCopy: () -> Unit) {
    val app = LocalContext.current.app
    val store = app.repository.settings
    // Grava mesmo que a pessoa volte logo depois do toque.
    val scope = app.appScope
    val settings = store.settings.collectAsState(initial = null).value ?: return
    var apiKey by rememberSaveable { mutableStateOf(settings.apiKey) }
    var userName by rememberSaveable { mutableStateOf(settings.userName) }

    val context = LocalContext.current.applicationContext
    var allowed by remember { mutableStateOf(MeetingReminder.allowed(context)) }
    LifecycleResumeEffect(Unit) {
        allowed = MeetingReminder.allowed(context)
        onPauseOrDispose {}
    }
    val permissions =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            allowed = MeetingReminder.allowed(context)
            scope.launch { MeetingReminder.reschedule(context) }
            if (!allowed) {
                val text = "Para avisar, o Tawk precisa do calendário e das notificações. Libere nas configurações do Android."
                Toast.makeText(context, text, Toast.LENGTH_LONG).show()
            }
        }

    SettingsPage(onBack) {
        ModeSection(settings.mode, { scope.launch { store.setMode(it) } }) { it.summary }
        ThemeSection(settings.theme) { scope.launch { store.setTheme(it) } }

        SectionLabel("Reuniões do calendário")
        SwitchRow(
            title = "Perguntar se quer gravar",
            checked = settings.askToRecord && allowed,
            onChange = { on ->
                scope.launch {
                    store.setAskToRecord(on)
                    MeetingReminder.reschedule(context)
                }
                if (on && !allowed) permissions.launch(MeetingReminder.permissions.toTypedArray())
            },
            summary = "Na hora de cada reunião, um aviso com o botão Gravar",
        )

        SectionLabel("Idioma da transcrição")
        FlowRow(Modifier.padding(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            languages.forEach { (code, label) ->
                AppFilterChip(settings.language == code, label, { scope.launch { store.setLanguage(code) } })
            }
        }

        if (settings.mode.isFull) {
            SectionLabel("Notas com IA")
            Column(Modifier.padding(horizontal = Space.screen), verticalArrangement = Arrangement.spacedBy(Space.m)) {
                OutlinedTextField(
                    value = userName,
                    onValueChange = {
                        userName = it
                        scope.launch { store.setUserName(it) }
                    },
                    label = { Text("Seu nome (aparece nas notas)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = {
                        apiKey = it
                        scope.launch { store.setApiKey(it) }
                    },
                    label = { Text("Chave da API da Anthropic (opcional)") },
                    placeholder = { Text("sk-ant-…") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SettingsNote(
                "Sem chave, o app manda notas, transcrição e perguntas para o app Claude, usando o seu plano. " +
                    "Com uma chave da API, cobrada à parte, as notas são geradas aqui dentro. A chave fica só neste aparelho.",
            )
            ActionRow("Modelos de nota", openTemplates, summary = "Como a IA organiza cada tipo de reunião", icon = AppIcons.FileText)
        }

        val copy by app.noteCopy.copy.state
            .collectAsState()
        // Uma cópia já ligada continua à vista em qualquer modo.
        if (!settings.mode.isUltra || copy.connected) {
            SectionLabel("Cópia de segurança")
            ActionRow("Cópia no GitHub", openCopy, summary = copy.summary, icon = AppIcons.Cloud)
        }

        SectionLabel("Privacidade")
        SettingsNote(
            "O áudio nunca é gravado em arquivo: só o texto fica salvo, no próprio aparelho. " +
                "Notas e transcrições só saem do celular quando você pede notas com IA, usa o chat, compartilha ou liga a cópia no GitHub.",
        )
    }
}
