package com.snowflakes.notes.recording

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.snowflakes.notes.MainActivity
import com.snowflakes.notes.R
import com.snowflakes.notes.SnowflakesApp
import com.snowflakes.notes.app
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class RecordingState(
    val meetingId: Long? = null,
    val partial: String = "",
    val error: String? = null,
) {
    val isRecording: Boolean get() = meetingId != null
}

/** Estado da transcrição, observado pelas telas. */
object RecordingManager {
    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    internal fun set(state: RecordingState) {
        _state.value = state
    }

    fun start(context: Context, meetingId: Long, language: String) {
        val intent = Intent(context, TranscriptionService::class.java)
            .putExtra(TranscriptionService.EXTRA_MEETING_ID, meetingId)
            .putExtra(TranscriptionService.EXTRA_LANGUAGE, language)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop(context: Context) {
        context.startService(
            Intent(context, TranscriptionService::class.java).setAction(TranscriptionService.ACTION_STOP)
        )
    }
}

/**
 * Transcreve pelo microfone com o reconhecimento de voz do Android, em ciclos contínuos.
 * Só o texto é salvo; o áudio nunca é gravado em arquivo.
 */
class TranscriptionService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var meetingId: Long = -1
    private var language: String = "pt-BR"
    private var running = false
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopEverything()
            return START_NOT_STICKY
        }
        val id = intent?.getLongExtra(EXTRA_MEETING_ID, -1L) ?: -1L
        if (id < 0) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (running && id != meetingId) stopRecognizer()
        meetingId = id
        language = intent?.getStringExtra(EXTRA_LANGUAGE) ?: "pt-BR"

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        } else 0
        ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), type)

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            RecordingManager.set(RecordingState(error = "Reconhecimento de voz indisponível neste aparelho."))
            stopEverything()
            return START_NOT_STICKY
        }
        running = true
        RecordingManager.set(RecordingState(meetingId = meetingId))
        markStarted()
        startListening()
        return START_NOT_STICKY
    }

    private fun markStarted() {
        val id = meetingId
        app.appScope.launch { app.repository.markStarted(id) }
    }

    private fun recognizerIntent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 4000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 4000L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 60_000L)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
    }

    private fun startListening() {
        if (!running) return
        val r = recognizer ?: SpeechRecognizer.createSpeechRecognizer(this).also {
            it.setRecognitionListener(listener)
            recognizer = it
        }
        r.startListening(recognizerIntent())
    }

    private fun restart(delayMs: Long = 150) {
        if (!running) return
        handler.postDelayed({ startListening() }, delayMs)
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull().orEmpty()
            RecordingManager.set(RecordingState(meetingId = meetingId, partial = text))
        }

        override fun onResults(results: Bundle?) {
            val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                val segment = "[${timeFormat.format(Date())}] $text\n"
                val id = meetingId
                app.appScope.launch { app.repository.appendTranscript(id, segment) }
            }
            RecordingManager.set(RecordingState(meetingId = meetingId))
            restart()
        }

        override fun onError(error: Int) {
            when (error) {
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    RecordingManager.set(RecordingState(error = "Permissão de microfone negada."))
                    stopEverything()
                }
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                    recognizer?.cancel()
                    restart(500)
                }
                SpeechRecognizer.ERROR_CLIENT, SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> {
                    recognizer?.destroy()
                    recognizer = null
                    restart(500)
                }
                SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                    RecordingManager.set(
                        RecordingState(error = "O idioma $language não está disponível no reconhecimento de voz.")
                    )
                    stopEverything()
                }
                // Silêncio, nada reconhecido, rede lenta: só recomeça.
                else -> restart(if (error == SpeechRecognizer.ERROR_NETWORK) 1000 else 150)
            }
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).putExtra(MainActivity.EXTRA_MEETING_ID, meetingId)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this, 1,
            Intent(this, TranscriptionService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, SnowflakesApp.RECORDING_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Transcrevendo a reunião")
            .setContentText("O áudio não é guardado, só o texto.")
            .setOngoing(true)
            .setContentIntent(open)
            .addAction(0, "Parar", stop)
            .build()
    }

    private fun stopRecognizer() {
        handler.removeCallbacksAndMessages(null)
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
    }

    private fun stopEverything() {
        running = false
        stopRecognizer()
        if (meetingId >= 0) {
            val id = meetingId
            app.appScope.launch { app.repository.markEnded(id) }
        }
        val error = RecordingManager.state.value.error
        RecordingManager.set(RecordingState(error = error))
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        running = false
        stopRecognizer()
        if (RecordingManager.state.value.isRecording) RecordingManager.set(RecordingState())
        super.onDestroy()
    }

    companion object {
        const val EXTRA_MEETING_ID = "meeting_id"
        const val EXTRA_LANGUAGE = "language"
        const val ACTION_STOP = "com.snowflakes.notes.STOP"
        private const val NOTIFICATION_ID = 42
    }
}
