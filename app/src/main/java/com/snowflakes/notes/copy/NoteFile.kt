package com.snowflakes.notes.copy

import br.luan.familia.plainText
import com.snowflakes.notes.data.Meeting
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Uma nota como arquivo Markdown, que se lê no GitHub e volta inteira para o app. As marcas `<!-- tawk:... -->` separam as
 * partes e não aparecem na leitura.
 */
object NoteFile {
    const val FOLDER = "notas"
    private const val MINE = "<!-- tawk:minhas-notas -->"
    private const val AI = "<!-- tawk:notas-da-ia -->"
    private const val TRANSCRIPT = "<!-- tawk:transcricao -->"
    private const val END = "<!-- tawk:fim -->"
    private val SEPARATORS = Regex("[^a-z0-9]+")
    private val BREAKS = Regex("\\s+")

    class Note(
        val meeting: Meeting,
        val folder: String,
    )

    /** O instante de criação, que não muda e não se repete, identifica a nota mesmo depois de reinstalar. */
    fun id(meeting: Meeting): String = meeting.createdAt.toString(36)

    /** `notas/2026-12-24_visita-a-obra_mj2k9x1a.md`, pelo guia de nomes, com o identificador no fim. */
    fun path(meeting: Meeting): String {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(meeting.startedAt ?: meeting.createdAt))
        val words =
            plainText(meeting.title)
                .split(SEPARATORS)
                .filter { it.isNotEmpty() }
                .take(6)
                .map { it.take(24) }
        return "$FOLDER/${day}_${words.joinToString("-").ifEmpty { "reuniao" }}_${id(meeting)}.md"
    }

    fun write(meeting: Meeting, folder: String): String =
        buildString {
            appendLine("---")
            field("titulo", meeting.title)
            field("criada", meeting.createdAt)
            field("inicio", meeting.startedAt)
            field("fim", meeting.endedAt)
            field("participantes", meeting.attendees)
            field("pasta", folder)
            appendLine("---")
            appendLine()
            appendLine("# ${meeting.title.replace(BREAKS, " ").ifBlank { "Reunião" }}")
            part(MINE, "Minhas notas", meeting.myNotes)
            part(AI, "Notas da IA", meeting.enhancedNotes)
            part(TRANSCRIPT, "Transcrição", meeting.transcript)
        }

    private fun StringBuilder.field(name: String, value: Any?) {
        val text = value?.toString()?.replace(BREAKS, " ")?.trim()
        if (!text.isNullOrEmpty()) appendLine("$name: $text")
    }

    private fun StringBuilder.part(mark: String, title: String, text: String) {
        if (text.isEmpty()) return
        append("\n## $title\n\n$mark\n$text\n$END\n")
    }

    /** Nulo se o arquivo não for uma nota do Tawk. */
    fun read(text: String): Note? {
        val all = text.replace("\r\n", "\n")
        if (!all.startsWith("---\n")) return null
        val head = all.substring(4).substringBefore("\n---\n", "")
        val fields = head.lines().filter { ": " in it }.associate { it.substringBefore(": ") to it.substringAfter(": ") }
        val created = fields["criada"]?.toLongOrNull() ?: return null

        fun part(mark: String) = all.substringAfter("$mark\n", "").substringBefore("\n$END\n", "")
        val meeting =
            Meeting(
                title = fields["titulo"].orEmpty(),
                createdAt = created,
                startedAt = fields["inicio"]?.toLongOrNull(),
                endedAt = fields["fim"]?.toLongOrNull(),
                attendees = fields["participantes"].orEmpty(),
                myNotes = part(MINE),
                enhancedNotes = part(AI),
                transcript = part(TRANSCRIPT),
            )
        return Note(meeting, fields["pasta"].orEmpty())
    }
}
