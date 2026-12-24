package com.snowflakes.notes.recording

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.snowflakes.notes.MainActivity
import com.snowflakes.notes.app
import com.snowflakes.notes.calendar.CalendarEvent
import com.snowflakes.notes.calendar.MeetingReminder
import kotlinx.coroutines.launch

/**
 * Passagem sem tela entre um toque (widget ou aviso de reunião) e a nota que começa a transcrever.
 * Não é exportada: assim nenhum outro app consegue ligar o microfone pelo Tawk.
 */
class RecordActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val eventId = intent.getLongExtra(EVENT_ID, -1L)
        val title = intent.getStringExtra(EVENT_TITLE).orEmpty()
        val attendees = intent.getStringExtra(EVENT_ATTENDEES).orEmpty()
        val start = intent.getLongExtra(EVENT_START, 0L)
        if (eventId >= 0) MeetingReminder.dismiss(this, eventId)

        val app = app
        app.appScope.launch {
            val running = RecordingManager.state.value.meetingId
            app.pendingRecord.value =
                when {
                    // Já gravando: abre a nota em andamento, em vez de cortar a gravação.
                    running != null -> running
                    eventId >= 0 -> app.repository.meetingForEvent(eventId, title, attendees, start)
                    else -> app.repository.createMeeting()
                }
        }
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),
        )
        finish()
    }

    companion object {
        private const val EVENT_ID = "event_id"
        private const val EVENT_TITLE = "event_title"
        private const val EVENT_ATTENDEES = "event_attendees"
        private const val EVENT_START = "event_start"

        fun forEvent(context: Context, event: CalendarEvent): Intent =
            Intent(context, RecordActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EVENT_ID, event.id)
                .putExtra(EVENT_TITLE, event.title)
                .putExtra(EVENT_ATTENDEES, event.attendees.joinToString(", "))
                .putExtra(EVENT_START, event.start)
    }
}
