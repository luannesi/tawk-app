package com.snowflakes.notes.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** Modo de uso. O Minimalista vem pronto; o Completo mostra todas as opções. Trocar de modo não apaga nada. */
enum class AppMode(val label: String, val summary: String) {
    MINIMAL("Minimalista", "Anotar, transcrever e enviar para o Claude, já configurado. Pastas e chats ficam guardados."),
    FULL("Completo", "Todas as opções: calendário, pastas, chat, templates, chave da API e mais."),
}

data class Settings(
    val mode: AppMode = AppMode.MINIMAL,
    val apiKey: String = "",
    val language: String = "pt-BR",
    val userName: String = "",
)

class SettingsStore(private val context: Context) {
    private val apiKeyKey = stringPreferencesKey("anthropic_api_key")
    private val languageKey = stringPreferencesKey("language")
    private val userNameKey = stringPreferencesKey("user_name")

    private val modeKey = stringPreferencesKey("app_mode")

    /** Instalação nova começa no Minimalista. Quem atualiza de uma versão anterior continua com tudo o que já tinha. */
    private val initialMode: AppMode by lazy {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        if (info.firstInstallTime == info.lastUpdateTime) AppMode.MINIMAL else AppMode.FULL
    }

    val settings: Flow<Settings> = context.dataStore.data.map {
        Settings(
            mode = it[modeKey]?.let { name -> AppMode.entries.firstOrNull { m -> m.name == name } } ?: initialMode,
            apiKey = it[apiKeyKey] ?: "",
            language = it[languageKey] ?: "pt-BR",
            userName = it[userNameKey] ?: "",
        )
    }

    /** Grava o modo inicial na primeira abertura, para que uma atualização futura não o mude. */
    suspend fun keepInitialMode() {
        context.dataStore.edit { if (modeKey !in it) it[modeKey] = initialMode.name }
    }

    suspend fun setMode(mode: AppMode) {
        context.dataStore.edit { it[modeKey] = mode.name }
    }

    suspend fun current(): Settings = settings.first()

    /** Salva os campos do formulário. O modo é salvo à parte, por [setMode]. */
    suspend fun save(settings: Settings) {
        context.dataStore.edit {
            it[apiKeyKey] = settings.apiKey.trim()
            it[languageKey] = settings.language
            it[userNameKey] = settings.userName.trim()
        }
    }
}
