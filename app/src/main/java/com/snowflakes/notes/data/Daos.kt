package com.snowflakes.notes.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MeetingDao {
    @Query("SELECT * FROM meetings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Meeting>>

    @Query("SELECT * FROM meetings WHERE folderId = :folderId ORDER BY createdAt DESC")
    fun observeByFolder(folderId: Long): Flow<List<Meeting>>

    @Query("SELECT * FROM meetings WHERE id = :id")
    fun observe(id: Long): Flow<Meeting?>

    @Query("SELECT * FROM meetings WHERE id = :id")
    suspend fun get(id: Long): Meeting?

    @Query("SELECT * FROM meetings ORDER BY createdAt DESC LIMIT :limit")
    suspend fun recent(limit: Int): List<Meeting>

    @Query("SELECT * FROM meetings WHERE folderId = :folderId ORDER BY createdAt DESC")
    suspend fun byFolder(folderId: Long): List<Meeting>

    @Query(
        """
        SELECT * FROM meetings
        WHERE title LIKE '%' || :q || '%'
           OR myNotes LIKE '%' || :q || '%'
           OR transcript LIKE '%' || :q || '%'
           OR enhancedNotes LIKE '%' || :q || '%'
           OR attendees LIKE '%' || :q || '%'
        ORDER BY createdAt DESC
        """,
    )
    fun search(q: String): Flow<List<Meeting>>

    @Query("SELECT * FROM meetings WHERE calendarEventId = :eventId AND COALESCE(startedAt, createdAt) BETWEEN :from AND :to LIMIT 1")
    suspend fun byCalendarEvent(eventId: Long, from: Long, to: Long): Meeting?

    @Insert
    suspend fun insert(meeting: Meeting): Long

    @Query("UPDATE meetings SET transcript = transcript || :segment WHERE id = :id")
    suspend fun appendTranscript(id: Long, segment: String)

    @Query("UPDATE meetings SET title = :title WHERE id = :id")
    suspend fun setTitle(id: Long, title: String)

    @Query("UPDATE meetings SET myNotes = :notes WHERE id = :id")
    suspend fun setMyNotes(id: Long, notes: String)

    @Query("UPDATE meetings SET enhancedNotes = :notes, templateId = :templateId WHERE id = :id")
    suspend fun setEnhanced(id: Long, notes: String, templateId: Long?)

    @Query("UPDATE meetings SET attendees = :attendees WHERE id = :id")
    suspend fun setAttendees(id: Long, attendees: String)

    @Query("UPDATE meetings SET folderId = :folderId WHERE id = :id")
    suspend fun setFolder(id: Long, folderId: Long?)

    @Query("UPDATE meetings SET startedAt = :time WHERE id = :id AND startedAt IS NULL")
    suspend fun markStarted(id: Long, time: Long)

    @Query("UPDATE meetings SET endedAt = :time WHERE id = :id")
    suspend fun markEnded(id: Long, time: Long)

    @Query("UPDATE meetings SET transcript = :transcript WHERE id = :id")
    suspend fun setTranscript(id: Long, transcript: String)

    @Query("UPDATE meetings SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolder(folderId: Long)

    @Delete
    suspend fun delete(meeting: Meeting)
}

@Dao
interface FolderDao {
    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Folder>>

    @Query("SELECT * FROM folders WHERE id = :id")
    fun observe(id: Long): Flow<Folder?>

    @Insert
    suspend fun insert(folder: Folder): Long

    @Update
    suspend fun update(folder: Folder)

    @Delete
    suspend fun delete(folder: Folder)
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM templates ORDER BY builtIn DESC, name COLLATE NOCASE")
    fun observeAll(): Flow<List<NoteTemplate>>

    @Query("SELECT * FROM templates WHERE id = :id")
    suspend fun get(id: Long): NoteTemplate?

    @Query("SELECT COUNT(*) FROM templates")
    suspend fun count(): Int

    @Insert
    suspend fun insert(template: NoteTemplate): Long

    @Insert
    suspend fun insertAll(templates: List<NoteTemplate>)

    @Update
    suspend fun update(template: NoteTemplate)

    @Delete
    suspend fun delete(template: NoteTemplate)
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages WHERE scope = :scope AND scopeId = :scopeId ORDER BY createdAt")
    fun observe(scope: ChatScope, scopeId: Long): Flow<List<ChatMessage>>

    @Query("SELECT * FROM chat_messages WHERE scope = :scope AND scopeId = :scopeId ORDER BY createdAt")
    suspend fun list(scope: ChatScope, scopeId: Long): List<ChatMessage>

    @Insert
    suspend fun insert(message: ChatMessage): Long

    @Query("DELETE FROM chat_messages WHERE scope = :scope AND scopeId = :scopeId")
    suspend fun clear(scope: ChatScope, scopeId: Long)
}
