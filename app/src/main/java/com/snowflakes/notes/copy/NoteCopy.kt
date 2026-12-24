package com.snowflakes.notes.copy

import br.luan.familia.CopyItem
import br.luan.familia.RepoCopy
import br.luan.familia.RepoCopyJob
import com.snowflakes.notes.app
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.Repository
import com.snowflakes.notes.recording.RecordingManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.security.MessageDigest

/** Leva as notas ao repositório do GitHub e as traz de volta (docs/adr/app/0004). */
class NoteCopy(
    private val repository: Repository,
    val copy: RepoCopy,
) {
    /** Verdadeiro para tentar de novo depois. */
    fun run(): Boolean = copy.run(runBlocking { items() })

    private suspend fun items(): List<CopyItem> {
        val folders = repository.folders.first().associate { it.id to it.name }
        // A nota em gravação espera o fim, para não gerar uma versão a cada frase.
        val recording = RecordingManager.state.value.meetingId
        return repository.meetings.first().filterNot(::isEmpty).map { m ->
            val text = NoteFile.write(m, folders[m.folderId].orEmpty())
            val waiting = m.id == recording
            CopyItem(NoteFile.id(m), NoteFile.path(m), hash(text), waiting) { it.writeText(text) }
        }
    }

    private fun isEmpty(m: Meeting) = m.title.isBlank() && m.myNotes.isBlank() && m.enhancedNotes.isBlank() && m.transcript.isBlank()

    private fun hash(text: String) =
        MessageDigest
            .getInstance("SHA-256")
            .digest(text.toByteArray())
            .take(12)
            .joinToString("") { "%02x".format(it) }

    /** Só acrescenta o que falta: uma nota que já existe aqui nunca é trocada. */
    fun restore(): String {
        val notes = copy.readAll(NoteFile.FOLDER).mapNotNull { NoteFile.read(it.decodeToString()) }
        val added = runBlocking { repository.addMissing(notes) }
        return when {
            notes.isEmpty() -> "Não há notas neste repositório."
            added == 0 -> "Nada a restaurar: tudo o que está no repositório já está aqui."
            added == 1 -> "1 nota restaurada."
            else -> "$added notas restauradas."
        }
    }
}

class NoteCopyJob : RepoCopyJob() {
    override fun copy(): Boolean = app.noteCopy.run()
}
