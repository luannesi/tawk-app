package com.snowflakes.notes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.luan.familia.AppFilterChip
import br.luan.familia.AppIcons
import br.luan.familia.Familia
import br.luan.familia.IconAction
import br.luan.familia.QuietButton
import br.luan.familia.Space
import com.snowflakes.notes.app
import com.snowflakes.notes.data.ChatScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Prompts prontos, como as "Recipes" do Granola. */
data class Recipe(val label: String, val prompt: String)

val meetingRecipes =
    listOf(
        Recipe("O que ficou decidido?", "O que ficou decidido nesta reunião?"),
        Recipe("Itens de ação", "Liste todos os itens de ação, com responsável e prazo quando foram citados."),
        Recipe(
            "E-mail de follow-up",
            "Escreva um e-mail de follow-up para os participantes, com resumo, decisões e próximos passos. Tom profissional e cordial.",
        ),
        Recipe("Mensagem para o Slack", "Escreva uma atualização curta desta reunião para postar no Slack do time."),
        Recipe(
            "Feedback de coaching",
            "Me dê feedback de coaching sobre como conduzi a conversa: o que funcionou, o que posso melhorar e um exemplo concreto do que foi dito.",
        ),
        Recipe("Perguntas em aberto", "Quais perguntas ficaram sem resposta ou precisam de acompanhamento?"),
    )

val multiRecipes =
    listOf(
        Recipe("O que eu prometi?", "Quais compromissos e próximos passos ficaram comigo? Liste com reunião e prazo."),
        Recipe("Temas recorrentes", "Quais temas, problemas ou pedidos aparecem em mais de uma reunião?"),
        Recipe("Resumo da semana", "Faça um resumo das reuniões dos últimos 7 dias: principais decisões e pendências."),
        Recipe(
            "Atualização para liderança",
            "Escreva uma atualização curta para a liderança com o progresso, riscos e próximos passos que aparecem nessas reuniões.",
        ),
    )

@Composable
fun ChatPanel(
    scope: ChatScope,
    scopeId: Long,
    recipes: List<Recipe>,
    emptyHint: String,
    modifier: Modifier = Modifier,
) {
    val app = LocalContext.current.app
    val repo = app.repository
    val messages by remember(scope, scopeId) { repo.chat(scope, scopeId) }.collectAsState(initial = emptyList())
    val thinking by repo.thinking.collectAsState()
    val busy = "$scope:$scopeId" in thinking
    val settings by repo.settings.settings.collectAsState(initial = null)
    val hasKey = !settings?.apiKey.isNullOrBlank()
    val context = LocalContext.current
    var input by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, busy) {
        val count = messages.size + if (busy) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    fun send(text: String) {
        val q = text.trim()
        if (q.isEmpty() || busy) return
        input = ""
        if (hasKey) {
            app.appScope.launch { repo.ask(scope, scopeId, q) }
        } else {
            // Sem chave de API: manda pergunta + contexto das reuniões para o app Claude.
            app.appScope.launch {
                val prompt = repo.askPromptForSharing(scope, scopeId, q)
                withContext(Dispatchers.Main) { sendToClaudeApp(context, prompt) }
            }
        }
    }

    Column(modifier.fillMaxSize().imePadding()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = Space.screen, vertical = Space.l),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (messages.isEmpty() && !busy) {
                item {
                    Text(
                        if (hasKey) {
                            emptyHint
                        } else {
                            "$emptyHint\n\nSem chave de API, a pergunta vai para o app Claude junto com o conteúdo das reuniões, e a resposta aparece lá."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(messages, key = { it.id }) { msg ->
                val mine = msg.role == "user"
                Box(Modifier.fillMaxWidth(), contentAlignment = if (mine) Alignment.CenterEnd else Alignment.CenterStart) {
                    Box(
                        Modifier
                            .widthIn(max = 340.dp)
                            .background(
                                if (mine) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                MaterialTheme.shapes.medium,
                            ).padding(12.dp),
                    ) {
                        if (mine) {
                            Text(msg.text, style = MaterialTheme.typography.bodyLarge)
                        } else {
                            MarkdownText(msg.text)
                        }
                    }
                }
            }
            if (busy) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        Text("  Lendo as reuniões…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Space.screen),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            recipes.forEach { r -> AppFilterChip(false, r.label, { send(r.prompt) }) }
            if (messages.isNotEmpty()) {
                QuietButton("Limpar", { app.appScope.launch { repo.clearChat(scope, scopeId) } })
            }
        }
        Row(
            Modifier.padding(start = Space.screen, end = Space.m, top = Space.s, bottom = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Pergunte algo…") },
                maxLines = 4,
            )
            IconAction(AppIcons.Send, "Enviar", { send(input) }, enabled = input.isNotBlank() && !busy, tint = Familia.tokens.accent)
        }
    }
}
