package com.snowflakes.notes

import android.content.Context
import androidx.room.Room
import br.luan.familia.GitHubRepo
import br.luan.familia.RepoBlocked
import br.luan.familia.RepoCopy
import com.snowflakes.notes.ai.ClaudeService
import com.snowflakes.notes.copy.NoteCopy
import com.snowflakes.notes.copy.NoteCopyJob
import com.snowflakes.notes.copy.NoteFile
import com.snowflakes.notes.data.AppDatabase
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.Repository
import com.snowflakes.notes.data.SettingsStore
import com.snowflakes.notes.recording.RecordingManager
import com.snowflakes.notes.recording.RecordingState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NoteCopyTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private val github = FakeGitHub()
    private var online = true

    private inner class Phone {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        val notes = SettingsStore(context).let { Repository(db, it, ClaudeService(it)) }
        val copy =
            NoteCopy(
                notes,
                RepoCopy(context, NoteCopyJob::class.java) { r, t -> GitHubRepo(r, t, if (online) github.url else "http://127.0.0.1:1") },
            )

        fun all() = runBlocking { notes.meetings.first() }
    }

    private val phone = Phone()
    private val meeting =
        Meeting(
            title = "Visita à obra: bloco 2",
            createdAt = 1_798_000_000_000,
            startedAt = 1_798_000_060_000,
            endedAt = 1_798_003_600_000,
            attendees = "Ana, Bruno",
            myNotes = "## Um título meu\n- item: com dois pontos\n\n---\nfim",
            enhancedNotes = "## Próximos passos\n- **Ana**: enviar",
            transcript = "[10:00:00] bom dia\n[10:05:00] Momento importante\n",
        )

    @After fun close() {
        github.close()
        phone.db.close()
        RecordingManager.set(RecordingState())
    }

    private fun ready() = phone.copy.copy.connectTo("ana/tawk-data", github.token)

    @Test fun fileComesBackTheSame() {
        val note = NoteFile.read(NoteFile.write(meeting, "Obras"))!!
        assertEquals(meeting, note.meeting)
        assertEquals("Obras", note.folder)
        assertTrue(NoteFile.path(meeting).matches(Regex("notas/2026-\\d\\d-\\d\\d_visita-a-obra-bloco-2_[a-z0-9]+\\.md")))
        assertNull(NoteFile.read("# outro arquivo qualquer"))
    }

    @Test fun sendsOnlyWhatChangedAndFollowsRenamesAndDeletions() =
        runBlocking {
            ready()
            val id = phone.notes.createMeeting(meeting)
            phone.notes.createMeeting(Meeting(createdAt = 5))
            assertFalse(phone.copy.run())
            assertEquals("a nota vazia não vai", listOf(NoteFile.path(meeting)), github.paths)
            phone.copy.run()
            assertEquals("nada mudou, nada vai", 1, github.writes.get())

            phone.notes.setTitle(id, "Visita final")
            phone.copy.run()
            assertEquals(1, github.paths.size)
            assertTrue("visita-final" in github.paths.single())

            // Alguém mexeu no arquivo pelo GitHub: na cópia, vale o que está no celular.
            github.write(github.paths.single(), "estragado".toByteArray())
            phone.notes.setMyNotes(id, "nota nova")
            phone.copy.run()
            assertTrue("nota nova" in github.text(github.paths.single())!!)

            phone.notes.deleteMeeting(phone.notes.getMeeting(id)!!)
            phone.copy.run()
            assertEquals(emptyList<String>(), github.paths)
        }

    @Test fun restoresOnANewPhoneWithoutRepeating() =
        runBlocking {
            ready()
            val folder = phone.notes.createFolder("Obras")
            phone.notes.createMeeting(meeting.copy(folderId = folder))
            phone.copy.run()

            val other = Phone()
            assertEquals("1 nota restaurada.", other.copy.restore())
            val back = other.all().single()
            assertEquals(meeting, back.copy(id = 0, folderId = null))
            assertEquals(
                "Obras",
                other.notes.folders
                    .first()
                    .single { it.id == back.folderId }
                    .name,
            )
            assertEquals("Nada a restaurar: tudo o que está no repositório já está aqui.", other.copy.restore())
            other.db.close()
        }

    @Test fun aNoteBeingRecordedWaits() =
        runBlocking {
            ready()
            val id = phone.notes.createMeeting(meeting)
            RecordingManager.set(RecordingState(meetingId = id))
            phone.copy.run()
            assertEquals(0, github.writes.get())
            RecordingManager.set(RecordingState())
            phone.copy.run()
            assertEquals(1, github.writes.get())
        }

    @Test fun problemsAreExplained() =
        runBlocking {
            github.private = false
            assertTrue(runCatching { ready() }.exceptionOrNull() is RepoBlocked)
            assertFalse(phone.copy.copy.state.value.connected)
            github.private = true
            ready()
            phone.notes.createMeeting(meeting)
            online = false
            assertTrue("sem rede, tenta depois", phone.copy.run())
            online = true
            github.token = "github_pat_trocada_1234567890"
            assertFalse("não adianta repetir", phone.copy.run())
            assertTrue("venceu" in phone.copy.copy.state.value.error)
            phone.copy.copy.disconnect()
            assertFalse(phone.copy.copy.state.value.connected)
        }
}
