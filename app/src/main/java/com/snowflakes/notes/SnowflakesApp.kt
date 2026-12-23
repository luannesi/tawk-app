package com.snowflakes.notes

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.snowflakes.notes.ai.ClaudeService
import com.snowflakes.notes.calendar.CalendarRepository
import com.snowflakes.notes.data.AppDatabase
import com.snowflakes.notes.data.Repository
import com.snowflakes.notes.data.SettingsStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SnowflakesApp : Application() {
    /** Escopo que sobrevive à navegação, para chamadas à IA não se perderem ao trocar de tela. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: Repository
        private set
    lateinit var calendar: CalendarRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val settings = SettingsStore(this)
        repository = Repository(AppDatabase.build(this), settings, ClaudeService(settings))
        calendar = CalendarRepository(this)
        appScope.launch { settings.keepInitialMode() }
        appScope.launch { repository.seedTemplatesIfEmpty() }

        val channel =
            NotificationChannel(
                RECORDING_CHANNEL,
                "Transcrição em andamento",
                NotificationManager.IMPORTANCE_LOW,
            )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        const val RECORDING_CHANNEL = "recording"
    }
}

val Context.app: SnowflakesApp get() = applicationContext as SnowflakesApp
