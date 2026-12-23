package com.snowflakes.notes.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CalendarEvent(
    val id: Long,
    val title: String,
    val start: Long,
    val end: Long,
    val attendees: List<String>,
)

/** Lê os eventos do calendário do aparelho (Google, Outlook ou outro sincronizado). */
class CalendarRepository(private val context: Context) {
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    suspend fun upcoming(hoursAhead: Int = 24): List<CalendarEvent> =
        withContext(Dispatchers.IO) {
            if (!hasPermission()) return@withContext emptyList()
            val now = System.currentTimeMillis()
            val from = now - 60 * 60 * 1000L // inclui reuniões que começaram há até 1 hora
            val to = now + hoursAhead * 60 * 60 * 1000L
            val uri =
                CalendarContract.Instances.CONTENT_URI
                    .buildUpon()
                    .also {
                        ContentUris.appendId(it, from)
                        ContentUris.appendId(it, to)
                    }.build()
            val projection =
                arrayOf(
                    CalendarContract.Instances.EVENT_ID,
                    CalendarContract.Instances.TITLE,
                    CalendarContract.Instances.BEGIN,
                    CalendarContract.Instances.END,
                    CalendarContract.Instances.ALL_DAY,
                    CalendarContract.Instances.SELF_ATTENDEE_STATUS,
                )
            val events = mutableListOf<CalendarEvent>()
            context.contentResolver
                .query(uri, projection, null, null, "${CalendarContract.Instances.BEGIN} ASC")
                ?.use { c ->
                    while (c.moveToNext()) {
                        if (c.getInt(4) == 1) continue // ignora eventos de dia inteiro
                        if (c.getInt(5) == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED) continue
                        val end = c.getLong(3)
                        if (end < now) continue
                        val id = c.getLong(0)
                        events +=
                            CalendarEvent(
                                id = id,
                                title = c.getString(1) ?: "Reunião",
                                start = c.getLong(2),
                                end = end,
                                attendees = attendees(id),
                            )
                    }
                }
            events
        }

    private fun attendees(eventId: Long): List<String> {
        val names = mutableListOf<String>()
        context.contentResolver
            .query(
                CalendarContract.Attendees.CONTENT_URI,
                arrayOf(CalendarContract.Attendees.ATTENDEE_NAME, CalendarContract.Attendees.ATTENDEE_EMAIL),
                "${CalendarContract.Attendees.EVENT_ID} = ?",
                arrayOf(eventId.toString()),
                null,
            )?.use { c ->
                while (c.moveToNext()) {
                    val name = c.getString(0)?.takeIf { it.isNotBlank() } ?: c.getString(1)
                    if (!name.isNullOrBlank()) names += name
                }
            }
        return names
    }
}
