package com.snowflakes.notes.data

import com.snowflakes.notes.ai.ClaudeService
import com.snowflakes.notes.ai.Prompts
import com.snowflakes.notes.copy.NoteFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

private const val HALF_DAY = 12 * 60 * 60 * 1000L

/** Ponto único de acesso aos dados e à IA para as telas. */
class Repository(
    private val db: AppDatabase,
    val settings: SettingsStore,
    private val claude: ClaudeService,
) {
    val meetings: Flow<List<Meeting>> = db.meetings().observeAll()
    val folders: Flow<List<Folder>> = db.folders().observeAll()
    val templates: Flow<List<NoteTemplate>> = db.templates().observeAll()

    /** Ids de reuniões com notas sendo geradas, para a interface mostrar progresso. */
    private val _enhancing = MutableStateFlow<Set<Long>>(emptySet())
    val enhancing: StateFlow<Set<Long>> = _enhancing.asStateFlow()

    /** Escopos de chat aguardando resposta ("MEETING:12", "ALL:0"...). */
    private val _thinking = MutableStateFlow<Set<String>>(emptySet())
    val thinking: StateFlow<Set<String>> = _thinking.asStateFlow()

    suspend fun seedTemplatesIfEmpty() {
        if (db.templates().count() == 0) db.templates().insertAll(BuiltInTemplates.all)
    }

    // Reuniões
    fun meeting(id: Long): Flow<Meeting?> = db.meetings().observe(id)

    fun meetingsInFolder(folderId: Long): Flow<List<Meeting>> = db.meetings().observeByFolder(folderId)

    fun search(query: String): Flow<List<Meeting>> = db.meetings().search(query.trim())

    suspend fun getMeeting(id: Long) = db.meetings().get(id)

    suspend fun createMeeting(meeting: Meeting = Meeting()): Long = db.meetings().insert(meeting)

    suspend fun setTitle(id: Long, title: String) = db.meetings().setTitle(id, title)

    suspend fun setMyNotes(id: Long, notes: String) = db.meetings().setMyNotes(id, notes)

    suspend fun setEnhancedNotes(id: Long, notes: String) =
        db.meetings().setEnhanced(id, notes, getMeeting(id)?.templateId)

    suspend fun setAttendees(id: Long, attendees: String) = db.meetings().setAttendees(id, attendees)

    suspend fun setTranscript(id: Long, transcript: String) = db.meetings().setTranscript(id, transcript)

    suspend fun moveToFolder(id: Long, folderId: Long?) = db.meetings().setFolder(id, folderId)

    suspend fun markStarted(id: Long) = db.meetings().markStarted(id, System.currentTimeMillis())

    suspend fun markEnded(id: Long) = db.meetings().markEnded(id, System.currentTimeMillis())

    /** Inclui as notas que ainda não existem aqui, com as pastas delas. Devolve quantas entraram. */
    suspend fun addMissing(notes: List<NoteFile.Note>): Int {
        val known = meetings.first().map { it.createdAt }.toMutableSet()
        val byName = folders.first().associate { it.name to it.id }.toMutableMap()
        var added = 0
        for (n in notes) {
            if (!known.add(n.meeting.createdAt)) continue
            val folder = n.folder.takeIf { it.isNotEmpty() }?.let { name -> byName[name] ?: createFolder(name).also { byName[name] = it } }
            createMeeting(n.meeting.copy(folderId = folder))
            added++
        }
        return added
    }

    suspend fun deleteMeeting(meeting: Meeting) = db.meetings().delete(meeting)

    suspend fun appendTranscript(id: Long, segment: String) = db.meetings().appendTranscript(id, segment)

    /** A nota desta reunião. Uma reunião que se repete tem o mesmo número no calendário, mas uma nota para cada dia. */
    suspend fun meetingForEvent(eventId: Long, title: String, attendees: String, start: Long): Long {
        db.meetings().byCalendarEvent(eventId, start - HALF_DAY, start + HALF_DAY)?.let { return it.id }
        return db.meetings().insert(
            Meeting(title = title, attendees = attendees, calendarEventId = eventId, startedAt = start),
        )
    }

    // Pastas
    fun folder(id: Long): Flow<Folder?> = db.folders().observe(id)

    suspend fun createFolder(name: String): Long = db.folders().insert(Folder(name = name.trim()))

    suspend fun renameFolder(folder: Folder, name: String) = db.folders().update(folder.copy(name = name.trim()))

    suspend fun deleteFolder(folder: Folder) {
        db.meetings().clearFolder(folder.id)
        db.chat().clear(ChatScope.FOLDER, folder.id)
        db.folders().delete(folder)
    }

    // Templates
    suspend fun saveTemplate(template: NoteTemplate) {
        if (template.id == 0L) db.templates().insert(template) else db.templates().update(template)
    }

    suspend fun deleteTemplate(template: NoteTemplate) = db.templates().delete(template)

    // IA: notas organizadas
    suspend fun enhance(meetingId: Long, templateId: Long) {
        _enhancing.update { it + meetingId }
        try {
            val meeting = db.meetings().get(meetingId) ?: return
            val template = db.templates().get(templateId) ?: BuiltInTemplates.all.first()
            val notes = claude.enhanceNotes(meeting, template, settings.current().userName)
            db.meetings().setEnhanced(meetingId, notes, template.id)
        } finally {
            _enhancing.update { it - meetingId }
        }
    }

    // IA: chat
    fun chat(scope: ChatScope, scopeId: Long): Flow<List<ChatMessage>> = db.chat().observe(scope, scopeId)

    suspend fun clearChat(scope: ChatScope, scopeId: Long) = db.chat().clear(scope, scopeId)

    suspend fun ask(scope: ChatScope, scopeId: Long, question: String) {
        val key = "$scope:$scopeId"
        val history = db.chat().list(scope, scopeId)
        db.chat().insert(ChatMessage(scope = scope, scopeId = scopeId, role = "user", text = question))
        _thinking.update { it + key }
        try {
            val (meetings, description) = chatContext(scope, scopeId)
            val answer =
                try {
                    claude.ask(meetings, history, question, description)
                } catch (e: Exception) {
                    "Não consegui responder agora. ${e.message ?: ""}".trim()
                }
            db.chat().insert(ChatMessage(scope = scope, scopeId = scopeId, role = "assistant", text = answer))
        } finally {
            _thinking.update { it - key }
        }
    }

    /** Reuniões que entram no contexto do chat e a descrição desse escopo. */
    suspend fun chatContext(scope: ChatScope, scopeId: Long): Pair<List<Meeting>, String> =
        when (scope) {
            ChatScope.MEETING -> listOfNotNull(db.meetings().get(scopeId)) to "uma reunião específica"
            ChatScope.FOLDER -> db.meetings().byFolder(scopeId) to "todas as reuniões de uma pasta"
            ChatScope.ALL -> {
                // Transcrições completas das mais recentes; nas mais antigas, só as notas.
                val all = db.meetings().recent(ALL_SCOPE_LIMIT)
                all.mapIndexed { i, m -> if (i < FULL_TRANSCRIPTS) m else m.copy(transcript = "") } to
                    "as ${all.size} reuniões mais recentes; transcrição completa só nas $FULL_TRANSCRIPTS últimas"
            }
        }

    /** Texto pronto para enviar ao app Claude: instruções do template + notas + transcrição. */
    suspend fun enhancePromptForSharing(meetingId: Long, templateId: Long): String? {
        val meeting = db.meetings().get(meetingId) ?: return null
        val template = db.templates().get(templateId) ?: BuiltInTemplates.all.first()
        db.meetings().setEnhanced(meetingId, meeting.enhancedNotes, template.id)
        return Prompts.enhanceForSharing(meeting, template, settings.current().userName)
    }

    suspend fun askPromptForSharing(scope: ChatScope, scopeId: Long, question: String): String {
        val (meetings, description) = chatContext(scope, scopeId)
        return Prompts.askForSharing(meetings, description, question)
    }

    companion object {
        private const val ALL_SCOPE_LIMIT = 100
        private const val FULL_TRANSCRIPTS = 15
    }
}
