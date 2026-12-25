package com.snowflakes.notes.recording

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.size
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.snowflakes.notes.MainActivity
import com.snowflakes.notes.R
import com.snowflakes.notes.SnowflakesApp
import com.snowflakes.notes.app
import com.snowflakes.notes.data.Moments
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.io.OutputStream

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
        val intent =
            Intent(context, TranscriptionService::class.java)
                .putExtra(TranscriptionService.EXTRA_MEETING_ID, meetingId)
                .putExtra(TranscriptionService.EXTRA_LANGUAGE, language)
        ContextCompat.startForegroundService(context, intent)
    }

    /** Marca o que está sendo dito agora como importante. */
    fun mark(context: Context) {
        if (!state.value.isRecording) return
        context.startService(
            Intent(context, TranscriptionService::class.java).setAction(TranscriptionService.ACTION_MARK),
        )
    }

    fun stop(context: Context) {
        context.startService(
            Intent(context, TranscriptionService::class.java).setAction(TranscriptionService.ACTION_STOP),
        )
    }
}

/**
 * Transcreve pelo microfone até a pessoa tocar em Parar. Só o texto é salvo; o áudio nunca vai para arquivo.
 *
 * Android 13+: o app mantém o microfone aberto (AudioRecord) e entrega o áudio direto ao reconhecimento
 * de voz numa sessão contínua ("segmented session"). Não há reinícios, então não há bipes.
 *
 * Android mais antigo, ou se o serviço de voz não aceitar esse modo: reconhecimento em ciclos,
 * com os sons do sistema silenciados enquanto a transcrição estiver ligada.
 */
class TranscriptionService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var meetingId: Long = -1
    private var language: String = "pt-BR"

    @Volatile private var running = false
    private var marks = 0

    // Modo contínuo (Android 13+)
    @Volatile private var continuousMode = false
    private var continuousGotResult = false
    private var audioThread: Thread? = null

    @Volatile private var audioOut: OutputStream? = null
    private var readSide: ParcelFileDescriptor? = null

    // Modo em ciclos: volumes silenciados para esconder os bipes
    private val mutedStreams = mutableListOf<Int>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopEverything()
            return START_NOT_STICKY
        }
        if (intent?.action == ACTION_MARK) {
            if (running) mark() else stopSelf()
            return START_NOT_STICKY
        }
        val id = intent?.getLongExtra(EXTRA_MEETING_ID, -1L) ?: -1L
        if (id < 0) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (running) {
            if (id == meetingId) return START_NOT_STICKY
            stopEngines()
            val previous = meetingId
            app.appScope.launch { app.repository.markEnded(previous) }
        }
        meetingId = id
        marks = 0
        language = intent?.getStringExtra(EXTRA_LANGUAGE) ?: "pt-BR"

        val type =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                0
            }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, buildNotification(), type)

        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            RecordingManager.set(RecordingState(error = "Reconhecimento de voz indisponível neste aparelho."))
            stopEverything()
            return START_NOT_STICKY
        }
        running = true
        RecordingManager.set(RecordingState(meetingId = meetingId))
        val idForDb = meetingId
        app.appScope.launch { app.repository.markStarted(idForDb) }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) startContinuous() else startCycling()
        return START_NOT_STICKY
    }

    private fun mark() {
        val id = meetingId
        val line = Moments.line()
        app.appScope.launch { app.repository.appendTranscript(id, line) }
        marks++
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, buildNotification())
    }

    private fun saveSegment(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val segment = "[${Moments.stamp()}] $clean\n"
        val id = meetingId
        app.appScope.launch { app.repository.appendTranscript(id, segment) }
        // Já está gravado: não pode voltar como frase em andamento ao parar.
        if (RecordingManager.state.value.meetingId == id) RecordingManager.set(RecordingState(meetingId = id))
    }

    private fun firstResult(bundle: Bundle?): String =
        bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()

    // ---------------- Modo contínuo (Android 13+) ----------------

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createRecognizer(): SpeechRecognizer =
        if (SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) {
            SpeechRecognizer.createOnDeviceSpeechRecognizer(this)
        } else {
            SpeechRecognizer.createSpeechRecognizer(this)
        }

    @SuppressLint("MissingPermission") // a tela só inicia o serviço com a permissão de microfone concedida
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun startContinuous() {
        continuousMode = true
        continuousGotResult = false
        val minBuffer = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val record =
            try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBuffer, SAMPLE_RATE * 2),
                )
            } catch (e: Exception) {
                null
            }
        if (record == null || record.state != AudioRecord.STATE_INITIALIZED) {
            record?.release()
            Log.w(TAG, "AudioRecord indisponível, usando modo em ciclos")
            continuousMode = false
            startCycling()
            return
        }
        record.startRecording()
        audioThread =
            Thread {
                val buffer = ByteArray(3200) // 100 ms de áudio
                try {
                    while (running && continuousMode) {
                        val n = record.read(buffer, 0, buffer.size)
                        if (n <= 0) continue
                        try {
                            audioOut?.write(buffer, 0, n)
                        } catch (e: IOException) {
                            // A sessão de reconhecimento fechou o canal; descarta até a próxima abrir.
                            audioOut = null
                        }
                    }
                } finally {
                    record.stop()
                    record.release()
                }
            }.apply {
                name = "mic"
                start()
            }
        openSession()
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun openSession() {
        if (!running || !continuousMode) return
        closePipe()
        val pipe = ParcelFileDescriptor.createPipe()
        readSide = pipe[0]
        audioOut = ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])

        val intent =
            Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
                putExtra(RecognizerIntent.EXTRA_SEGMENTED_SESSION, RecognizerIntent.EXTRA_AUDIO_SOURCE)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, pipe[0])
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, SAMPLE_RATE)
            }
        val r =
            recognizer ?: createRecognizer().also {
                it.setRecognitionListener(continuousListener)
                recognizer = it
            }
        r.startListening(intent)
    }

    private val continuousListener =
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onPartialResults(partialResults: Bundle?) {
                RecordingManager.set(RecordingState(meetingId = meetingId, partial = firstResult(partialResults)))
            }

            override fun onSegmentResults(segmentResults: Bundle) {
                continuousGotResult = true
                saveSegment(firstResult(segmentResults))
                RecordingManager.set(RecordingState(meetingId = meetingId))
            }

            override fun onResults(results: Bundle?) {
                // Alguns serviços entregam o último trecho aqui.
                continuousGotResult = true
                saveSegment(firstResult(results))
                RecordingManager.set(RecordingState(meetingId = meetingId))
                reopenLater()
            }

            override fun onEndOfSegmentedSession() {
                reopenLater()
            }

            override fun onError(error: Int) {
                if (!running) return
                Log.w(TAG, "Erro no modo contínuo: $error")
                if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                    RecordingManager.set(RecordingState(error = "Permissão de microfone negada."))
                    stopEverything()
                    return
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                ) {
                    // Pede ao sistema para baixar o pacote de voz do idioma para as próximas vezes.
                    runCatching {
                        recognizer?.triggerModelDownload(Intent().putExtra(RecognizerIntent.EXTRA_LANGUAGE, language))
                    }
                }
                if (!continuousGotResult) {
                    // O serviço de voz não aceita o modo contínuo: troca para o modo em ciclos.
                    switchToCycling()
                } else {
                    recognizer?.destroy()
                    recognizer = null
                    reopenLater(500)
                }
            }
        }

    private fun reopenLater(delayMs: Long = 100) {
        if (!running || !continuousMode) return
        handler.postDelayed({
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) openSession()
        }, delayMs)
    }

    private fun switchToCycling() {
        continuousMode = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.destroy()
        recognizer = null
        closePipe()
        audioThread?.join(500)
        audioThread = null
        startCycling()
    }

    private fun closePipe() {
        runCatching { audioOut?.close() }
        audioOut = null
        runCatching { readSide?.close() }
        readSide = null
    }

    // ---------------- Modo em ciclos (fallback) ----------------

    private fun startCycling() {
        muteSystemSounds()
        startListeningCycle()
    }

    private fun cycleIntent() =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
        }

    private fun startListeningCycle() {
        if (!running || continuousMode) return
        // Recria o reconhecedor a cada ciclo: em vários aparelhos reaproveitar faz ele parar de vez.
        recognizer?.destroy()
        recognizer =
            SpeechRecognizer.createSpeechRecognizer(this).also {
                it.setRecognitionListener(cycleListener)
                it.startListening(cycleIntent())
            }
    }

    private fun restartCycle(delayMs: Long = 100) {
        if (!running || continuousMode) return
        handler.postDelayed({ startListeningCycle() }, delayMs)
    }

    private val cycleListener =
        object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {}

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onPartialResults(partialResults: Bundle?) {
                RecordingManager.set(RecordingState(meetingId = meetingId, partial = firstResult(partialResults)))
            }

            override fun onResults(results: Bundle?) {
                saveSegment(firstResult(results))
                RecordingManager.set(RecordingState(meetingId = meetingId))
                restartCycle()
            }

            override fun onError(error: Int) {
                if (!running) return
                when (error) {
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                        RecordingManager.set(RecordingState(error = "Permissão de microfone negada."))
                        stopEverything()
                    }
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> {
                        RecordingManager.set(
                            RecordingState(error = "O idioma $language não está disponível no reconhecimento de voz."),
                        )
                        stopEverything()
                    }
                    // Silêncio, nada reconhecido, ocupado, rede: só recomeça.
                    else -> restartCycle(if (error == SpeechRecognizer.ERROR_NETWORK) 1000 else 250)
                }
            }
        }

    private fun muteSystemSounds() {
        val am = getSystemService(AudioManager::class.java) ?: return
        listOf(AudioManager.STREAM_MUSIC, AudioManager.STREAM_SYSTEM, AudioManager.STREAM_NOTIFICATION).forEach { stream ->
            runCatching {
                if (!am.isStreamMute(stream)) {
                    am.adjustStreamVolume(stream, AudioManager.ADJUST_MUTE, 0)
                    mutedStreams += stream
                }
            }
        }
    }

    private fun restoreSystemSounds() {
        val am = getSystemService(AudioManager::class.java) ?: return
        mutedStreams.forEach { runCatching { am.adjustStreamVolume(it, AudioManager.ADJUST_UNMUTE, 0) } }
        mutedStreams.clear()
    }

    // ---------------- Comum ----------------

    private fun buildNotification(): Notification {
        val open =
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_MEETING_ID, meetingId)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        val stop =
            PendingIntent.getService(
                this,
                1,
                Intent(this, TranscriptionService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val mark =
            PendingIntent.getService(
                this,
                2,
                Intent(this, TranscriptionService::class.java).setAction(ACTION_MARK),
                PendingIntent.FLAG_IMMUTABLE,
            )
        val text =
            when (marks) {
                0 -> "Toque em Parar quando terminar. O áudio não é guardado."
                1 -> "1 momento importante marcado."
                else -> "$marks momentos importantes marcados."
            }
        return NotificationCompat
            .Builder(this, SnowflakesApp.RECORDING_CHANNEL)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Transcrevendo a reunião")
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(open)
            .addAction(0, "Marcar momento", mark)
            .addAction(0, "Parar", stop)
            .build()
    }

    private fun stopEngines() {
        val wasContinuous = continuousMode
        running = false
        continuousMode = false
        handler.removeCallbacksAndMessages(null)
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        closePipe()
        if (wasContinuous) audioThread?.join(500)
        audioThread = null
        restoreSystemSounds()
    }

    private fun stopEverything() {
        // A frase em andamento ainda não virou trecho: sem isto, ela se perderia.
        if (running) saveSegment(RecordingManager.state.value.partial)
        stopEngines()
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
        stopEngines()
        if (RecordingManager.state.value.isRecording) RecordingManager.set(RecordingState())
        super.onDestroy()
    }

    companion object {
        const val EXTRA_MEETING_ID = "meeting_id"
        const val EXTRA_LANGUAGE = "language"
        const val ACTION_MARK = "com.snowflakes.notes.MARK"
        const val ACTION_STOP = "com.snowflakes.notes.STOP"
        private const val NOTIFICATION_ID = 42
        private const val SAMPLE_RATE = 16000
        private const val TAG = "Transcription"
    }
}
