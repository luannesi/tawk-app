package com.snowflakes.notes.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class Settings(
    val apiKey: String = "",
    val language: String = "pt-BR",
    val userName: String = "",
)

class SettingsStore(private val context: Context) {
    private val apiKeyKey = stringPreferencesKey("anthropic_api_key")
    private val languageKey = stringPreferencesKey("language")
    private val userNameKey = stringPreferencesKey("user_name")

    val settings: Flow<Settings> = context.dataStore.data.map {
        Settings(
            apiKey = it[apiKeyKey] ?: "",
            language = it[languageKey] ?: "pt-BR",
            userName = it[userNameKey] ?: "",
        )
    }

    suspend fun current(): Settings = settings.first()

    suspend fun save(settings: Settings) {
        context.dataStore.edit {
            it[apiKeyKey] = settings.apiKey.trim()
            it[languageKey] = settings.language
            it[userNameKey] = settings.userName.trim()
        }
    }
}
