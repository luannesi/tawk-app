package com.snowflakes.notes

import android.app.NotificationManager
import androidx.test.core.app.ApplicationProvider
import com.snowflakes.notes.calendar.CalendarEvent
import com.snowflakes.notes.calendar.MeetingReminder
import com.snowflakes.notes.recording.RecordActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private const val MINUTE = 60_000L
private const val DAY = 24 * 60 * MINUTE

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MeetingReminderTest {
    private val app: SnowflakesApp get() = ApplicationProvider.getApplicationContext()
    private val now = 1_000 * DAY

    private fun event(id: Long, start: Long, minutes: Long = 60) =
        CalendarEvent(
            id,
            "Reunião $id",
            start,
            start + minutes * MINUTE,
            emptyList(),
        )

    @Test fun asksOnlyAboutWhatStartsNow() {
        val events =
            listOf(
                event(1, now - 40 * MINUTE),
                event(2, now - 3 * MINUTE),
                event(3, now),
                event(4, now + 30 * MINUTE),
                event(5, now - 5 * MINUTE, minutes = 4),
            )
        assertEquals(listOf(2L, 3L), MeetingReminder.starting(events, now).map { it.id })
        assertEquals(now + 30 * MINUTE, MeetingReminder.nextStart(events, now))
        assertNull(MeetingReminder.nextStart(events.take(3), now))
    }

    @Test fun asksOncePerMeeting() =
        runBlocking {
            val store = app.repository.settings
            assertTrue(store.markAsked("1-$now"))
            assertFalse(store.markAsked("1-$now"))
            assertTrue("a mesma reunião em outro dia", store.markAsked("1-${now + DAY}"))
        }

    @Test fun repeatingMeetingHasOneNotePerDay() =
        runBlocking {
            val monday = app.repository.meetingForEvent(9, "Semanal", "", now)
            assertEquals(monday, app.repository.meetingForEvent(9, "Semanal", "", now))
            assertNotEquals(monday, app.repository.meetingForEvent(9, "Semanal", "", now + 7 * DAY))
        }

    @Test fun nothingWithoutPermission() =
        runBlocking {
            MeetingReminder.ask(app, now)
            assertEquals(0, shadowOf(app.getSystemService(NotificationManager::class.java)).size())
        }

    @Test fun recordButtonOpensANoteForTheMeeting() {
        val event = event(12, now)
        Robolectric.buildActivity(RecordActivity::class.java, RecordActivity.forEvent(app, event)).create()
        val id = runBlocking { app.pendingRecord.first { it != null } }!!
        assertEquals("Reunião 12", runBlocking { app.repository.getMeeting(id) }?.title)
        app.pendingRecord.value = null
    }
}
