package br.luan.vozes

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min

const val TAXA = 16_000
private const val BYTES = 2

/** Áudio cru, 16 kHz, uma via, em arquivo temporário. */
object Som {
    fun segundos(f: File) = f.length() / BYTES / TAXA.toFloat()

    /** Grava até [parar] responder que sim. */
    @SuppressLint("MissingPermission")
    fun gravar(
        destino: File,
        parar: () -> Boolean,
    ) {
        val minimo = AudioRecord.getMinBufferSize(TAXA, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val r =
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                TAXA,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minimo, TAXA * BYTES),
            )
        check(r.state == AudioRecord.STATE_INITIALIZED) { "O microfone está ocupado" }
        try {
            r.startRecording()
            val b = ByteArray(TAXA / 5 * BYTES)
            destino.outputStream().use { o ->
                while (!parar()) {
                    val n = r.read(b, 0, b.size)
                    if (n > 0) o.write(b, 0, n)
                }
            }
        } finally {
            r.stop()
            r.release()
        }
    }

    fun ler(
        f: File,
        inicio: Float,
        fim: Float,
    ): FloatArray {
        val de = (inicio * TAXA).toLong() * BYTES
        val n = min((fim * TAXA).toLong() * BYTES, f.length() - f.length() % BYTES) - de
        if (n <= 0) return FloatArray(0)
        val b = ByteArray(n.toInt())
        RandomAccessFile(f, "r").use {
            it.seek(de)
            it.readFully(b)
        }
        val s = ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        return FloatArray(s.remaining()) { s.get(it) / 32768f }
    }

    @Suppress("DEPRECATION")
    fun tocar(amostras: FloatArray): AudioTrack {
        val t =
            AudioTrack(
                AudioManager.STREAM_MUSIC,
                TAXA,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_FLOAT,
                amostras.size * Float.SIZE_BYTES,
                AudioTrack.MODE_STATIC,
            )
        t.write(amostras, 0, amostras.size, AudioTrack.WRITE_BLOCKING)
        t.play()
        return t
    }
}
