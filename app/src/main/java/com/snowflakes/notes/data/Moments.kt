package com.snowflakes.notes.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Momentos importantes: uma linha no meio da transcrição, na hora do toque (docs/adr/app/0003). Por ser texto, a marca vai
 * junto ao compartilhar, exportar e pedir as notas.
 */
object Moments {
    const val LABEL = "Momento importante"
    private const val BEFORE_SECONDS = 40
    private const val DAY = 24 * 3600
    private val TIME = Regex("^\\[(\\d{2}):(\\d{2}):(\\d{2})] ?(.*)$")

    /** Uma linha da transcrição: [mark] é o toque; [near] é o que foi dito em volta dele. */
    data class Line(
        val text: String,
        val mark: Boolean,
        val near: Boolean,
    )

    fun stamp(date: Date = Date()): String = SimpleDateFormat("HH:mm:ss", Locale.US).format(date)

    fun line(date: Date = Date()): String = "[${stamp(date)}] $LABEL\n"

    fun has(transcript: String) = transcript.lineSequence().any(::isMark)

    fun count(transcript: String) = transcript.lineSequence().count(::isMark)

    private fun isMark(line: String) = TIME.matchEntire(line)?.groupValues?.get(4) == LABEL

    /**
     * Cada trecho leva a hora em que a fala terminou. Por isso contam os que terminaram pouco antes do toque e o primeiro
     * depois dele, que é o que estava sendo dito.
     */
    fun lines(transcript: String): List<Line> {
        val lines = transcript.trimEnd().lines()
        val times = lines.map(::seconds)
        val marks = lines.indices.filter { isMark(lines[it]) }
        val near = mutableSetOf<Int>()
        for (m in marks) {
            val at = times[m] ?: continue
            for (i in m - 1 downTo 0) {
                val t = times[i] ?: continue
                if (Math.floorMod(at - t, DAY) > BEFORE_SECONDS) break
                near += i
            }
            (m + 1..lines.lastIndex).firstOrNull { it !in marks && times[it] != null }?.let { near += it }
        }
        return lines.mapIndexed { i, text -> Line(text, i in marks, i in near && i !in marks) }
    }

    private fun seconds(line: String): Int? =
        TIME.matchEntire(line)?.groupValues?.let { (_, h, m, s) -> h.toInt() * 3600 + m.toInt() * 60 + s.toInt() }
}
