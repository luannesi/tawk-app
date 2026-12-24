package com.snowflakes.notes

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import br.luan.familia.RepoCopy
import com.snowflakes.notes.ai.ClaudeService
import com.snowflakes.notes.calendar.CalendarRepository
import com.snowflakes.notes.copy.NoteCopy
import com.snowflakes.notes.copy.NoteCopyJob
import com.snowflakes.notes.data.AppDatabase
import com.snowflakes.notes.data.Repository
import com.snowflakes.notes.data.SettingsStore
import com.snowflakes.notes.recording.RecordWidget
import com.snowflakes.notes.recording.RecordingManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SnowflakesApp : Application() {
    /** Escopo que sobrevive à navegação, para chamadas à IA não se perderem ao trocar de tela. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: Repository
        private set
    lateinit var calendar: CalendarRepository
        private set

    lateinit var noteCopy: NoteCopy
        private set

    /** Nota que um toque no widget ou no aviso de reunião pediu para gravar, até a tela abrir. */
    val pendingRecord = MutableStateFlow<Long?>(null)

    override fun onCreate() {
        super.onCreate()
        val settings = SettingsStore(this)
        repository = Repository(AppDatabase.build(this), settings, ClaudeService(settings))
        calendar = CalendarRepository(this)
        noteCopy = NoteCopy(repository, RepoCopy(this, NoteCopyJob::class.java))
        // Cada mudança nas notas agenda uma cópia, se ela estiver ligada.
        appScope.launch {
            combine(
                repository.meetings,
                repository.folders,
                RecordingManager.state.map { it.isRecording }.distinctUntilChanged(),
            ) { _, _, _ -> }
                .collect { noteCopy.copy.schedule() }
        }
        appScope.launch { settings.keepInitialMode() }
        appScope.launch { repository.seedTemplatesIfEmpty() }
        // Também na abertura: se o sistema encerrou o app no meio de uma gravação, o widget volta ao normal.
        appScope.launch {
            RecordingManager.state
                .map { it.isRecording }
                .distinctUntilChanged()
                .collect { RecordWidget().refresh(this@SnowflakesApp) }
        }

        val channel =
            NotificationChannel(
                RECORDING_CHANNEL,
                "Transcrição em andamento",
                NotificationManager.IMPORTANCE_LOW,
            )
        val meetings =
            NotificationChannel(MEETING_CHANNEL, "Perguntar se quer gravar", NotificationManager.IMPORTANCE_HIGH)
        getSystemService(NotificationManager::class.java).createNotificationChannels(listOf(channel, meetings))
    }

    companion object {
        const val RECORDING_CHANNEL = "recording"
        const val MEETING_CHANNEL = "meetings"
    }
}

val Context.app: SnowflakesApp get() = applicationContext as SnowflakesApp
