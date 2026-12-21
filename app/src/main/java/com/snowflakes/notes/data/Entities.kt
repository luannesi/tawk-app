package com.snowflakes.notes.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "meetings", indices = [Index("folderId")])
data class Meeting(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val startedAt: Long? = null,
    val endedAt: Long? = null,
    val folderId: Long? = null,
    val templateId: Long? = null,
    /** Notas soltas que a pessoa escreve durante a reunião. */
    val myNotes: String = "",
    /** Transcrição feita no aparelho. O áudio nunca é guardado. */
    val transcript: String = "",
    /** Notas organizadas pela IA (Markdown). */
    val enhancedNotes: String = "",
    val attendees: String = "",
    val calendarEventId: Long? = null,
)

@Entity(tableName = "folders")
data class Folder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "templates")
data class NoteTemplate(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** Instruções para a IA: seções e foco das notas. */
    val instructions: String,
    val builtIn: Boolean = false,
)

enum class ChatScope { MEETING, FOLDER, ALL }

@Entity(tableName = "chat_messages", indices = [Index("scope", "scopeId")])
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scope: ChatScope,
    val scopeId: Long = 0,
    /** "user" ou "assistant". */
    val role: String,
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)
