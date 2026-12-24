package com.snowflakes.notes.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.errors.AnthropicIoException
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.errors.RateLimitException
import com.anthropic.errors.UnauthorizedException
import com.anthropic.models.beta.AnthropicBeta
import com.anthropic.models.beta.messages.BetaOutputConfig
import com.anthropic.models.beta.messages.BetaStopReason
import com.anthropic.models.beta.messages.MessageCreateParams
import com.snowflakes.notes.data.ChatMessage
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.NoteTemplate
import com.snowflakes.notes.data.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AiException(message: String) : Exception(message)

/**
 * Chama a API do Claude com o SDK oficial (anthropic-java).
 * A chave da API é informada pela pessoa nas Ajustes e fica só no aparelho.
 */
class ClaudeService(private val settingsStore: SettingsStore) {
    private var cachedKey: String? = null
    private var cachedClient: AnthropicClient? = null

    private suspend fun client(): AnthropicClient {
        val key = settingsStore.current().apiKey
        if (key.isBlank()) throw AiException("Adicione sua chave da API da Anthropic em Ajustes.")
        val existing = cachedClient
        if (existing != null && cachedKey == key) return existing
        return AnthropicOkHttpClient.builder().apiKey(key).build().also {
            cachedClient = it
            cachedKey = key
        }
    }

    private suspend fun send(
        system: String,
        history: List<Pair<String, String>>,
        effort: BetaOutputConfig.Effort,
    ): String =
        withContext(Dispatchers.IO) {
            val builder =
                MessageCreateParams
                    .builder()
                    .model(MODEL)
                    .maxTokens(16000L)
                    .system(system)
                    .outputConfig(BetaOutputConfig.builder().effort(effort).build())
                    // Se um filtro de segurança recusar o pedido, o servidor tenta outro modelo automaticamente.
                    .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                    .fallbacksDefault()
            history.forEach { (role, text) ->
                if (role == "assistant") builder.addAssistantMessage(text) else builder.addUserMessage(text)
            }
            val response =
                try {
                    client().beta().messages().create(builder.build())
                } catch (e: UnauthorizedException) {
                    throw AiException("A chave da API foi recusada. Confira em Ajustes.")
                } catch (e: RateLimitException) {
                    throw AiException("Limite de uso da API atingido. Tente de novo em instantes.")
                } catch (e: AnthropicServiceException) {
                    throw AiException("Erro da API (${e.statusCode()}): ${e.message}")
                } catch (e: AnthropicIoException) {
                    throw AiException("Sem conexão com a API. Verifique a internet.")
                }
            if (response.stopReason().orElse(null) == BetaStopReason.REFUSAL) {
                throw AiException("O modelo recusou este pedido.")
            }
            response
                .content()
                .mapNotNull { block -> block.text().orElse(null)?.text() }
                .joinToString("\n")
                .trim()
                .ifEmpty { throw AiException("A resposta veio vazia.") }
        }

    /** Junta as notas soltas com a transcrição e gera notas organizadas no formato do template. */
    suspend fun enhanceNotes(meeting: Meeting, template: NoteTemplate, userName: String): String =
        send(
            Prompts.enhanceSystem(template, userName),
            listOf("user" to Prompts.meetingMaterial(meeting)),
            BetaOutputConfig.Effort.MEDIUM,
        )

    /** Responde a uma pergunta usando uma ou várias reuniões como contexto. */
    suspend fun ask(
        meetings: List<Meeting>,
        history: List<ChatMessage>,
        question: String,
        scopeDescription: String,
    ): String {
        val turns = history.map { it.role to it.text } + ("user" to question)
        return send(Prompts.askSystem(meetings, scopeDescription), turns, BetaOutputConfig.Effort.MEDIUM)
    }

    companion object {
        const val MODEL = "claude-opus-5-5"
    }
}
