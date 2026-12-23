package com.snowflakes.notes.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.luan.familia.AppMode
import br.luan.familia.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** O que muda em cada modo, em uma frase. */
val AppMode.summary: String
    get() =
        when (this) {
            AppMode.ULTRA -> "Um toque para gravar, e o texto pronto para compartilhar"
            AppMode.MINIMAL -> "Notas, busca, transcrição e envio para o Claude"
            AppMode.FULL -> "Tudo: calendário, pastas, chat, modelos de nota e chave da API"
        }

data class Settings(
    val mode: AppMode = AppMode.MINIMAL,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val apiKey: String = "",
    val language: String = "pt-BR",
    val userName: String = "",
    /** Perguntar se é para gravar na hora de cada reunião. Só vale com acesso ao calendário e às notificações. */
    val askToRecord: Boolean = true,
)

class SettingsStore(private val context: Context) {
    private val apiKeyKey = stringPreferencesKey("anthropic_api_key")
    private val languageKey = stringPreferencesKey("language")
    private val userNameKey = stringPreferencesKey("user_name")

    private val askKey = booleanPreferencesKey("ask_to_record")
    private val askedKey = stringSetPreferencesKey("asked_meetings")

    private val modeKey = stringPreferencesKey("app_mode")

    private val themeKey = stringPreferencesKey("theme")
    private val initialMode: AppMode by lazy { AppMode.initial(context) }

    val settings: Flow<Settings> =
        context.dataStore.data.map {
            Settings(
                mode = AppMode.parse(it[modeKey]) ?: initialMode,
                theme = ThemeMode.entries.firstOrNull { t -> t.name == it[themeKey] } ?: ThemeMode.SYSTEM,
                apiKey = it[apiKeyKey] ?: "",
                language = it[languageKey] ?: "pt-BR",
                userName = it[userNameKey] ?: "",
                askToRecord = it[askKey] ?: true,
            )
        }

    /** Grava o modo inicial na primeira abertura, para que uma atualização futura não o mude. */
    suspend fun keepInitialMode() {
        context.dataStore.edit { if (modeKey !in it) it[modeKey] = initialMode.name }
    }

    suspend fun setMode(mode: AppMode) {
        context.dataStore.edit { it[modeKey] = mode.name }
    }

    suspend fun setAskToRecord(on: Boolean) {
        context.dataStore.edit { it[askKey] = on }
    }

    /** Anota que já perguntou por esta reunião. Falso se ela já estava anotada. */
    suspend fun markAsked(meeting: String): Boolean {
        var new = false
        context.dataStore.edit {
            val asked = it[askedKey].orEmpty()
            new = meeting !in asked
            // Guarda só as últimas: o suficiente para não repetir a pergunta.
            if (new) it[askedKey] = (asked.sortedBy { m -> m.substringAfterLast('-') }.takeLast(20) + meeting).toSet()
        }
        return new
    }

    suspend fun current(): Settings = settings.first()

    suspend fun setTheme(theme: ThemeMode) {
        context.dataStore.edit { it[themeKey] = theme.name }
    }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[languageKey] = language }
    }

    suspend fun setApiKey(key: String) {
        context.dataStore.edit { it[apiKeyKey] = key.trim() }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[userNameKey] = name.trim() }
    }
}
