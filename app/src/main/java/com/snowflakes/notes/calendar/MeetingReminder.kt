package com.snowflakes.notes.calendar

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.CalendarContract
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.snowflakes.notes.MainActivity
import com.snowflakes.notes.R
import com.snowflakes.notes.SnowflakesApp
import com.snowflakes.notes.app
import com.snowflakes.notes.recording.RecordActivity
import com.snowflakes.notes.recording.RecordingManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Na hora de cada reunião do calendário, pergunta se é para gravar.
 *
 * O Android não deixa um app ligar o microfone sozinho em segundo plano, e gravar uma conversa pede uma decisão da
 * pessoa. Por isso o app só avisa: a transcrição começa quando ela toca em Gravar.
 */
object MeetingReminder {
    private const val MINUTE = 60_000L
    private const val DAYS_AHEAD = 7
    private const val WATCH_JOB = 1
    internal const val ASK = "com.snowflakes.notes.ASK_TO_RECORD"

    /** As permissões que o aviso usa. */
    val permissions: List<String> =
        buildList {
            add(Manifest.permission.READ_CALENDAR)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) add(Manifest.permission.POST_NOTIFICATIONS)
        }

    fun allowed(context: Context): Boolean =
        permissions.all { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }

    /** Marca o aviso da próxima reunião. Chamado ao abrir o app, ao ligar o celular e quando o calendário muda. */
    suspend fun reschedule(context: Context, now: Long = System.currentTimeMillis()) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val alarm = alarm(context)
        if (!context.app.repository.settings.settings
                .first()
                .askToRecord || !allowed(context)
        ) {
            alarms.cancel(alarm)
            context.getSystemService(JobScheduler::class.java).cancel(WATCH_JOB)
            return
        }
        watchCalendar(context)
        val events = context.app.calendar.upcoming(DAYS_AHEAD * 24)
        // Sem reunião à vista, volta a olhar antes do fim do período lido.
        val at = nextStart(events, now) ?: (now + (DAYS_AHEAD - 1) * 24 * 60 * MINUTE)
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarm)
        } else {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, alarm)
        }
    }

    /** Início da próxima reunião que ainda não começou. */
    internal fun nextStart(events: List<CalendarEvent>, now: Long): Long? = events.map { it.start }.filter { it > now }.minOrNull()

    /** Reuniões que começam agora. A folga cobre o atraso que o Android pode dar ao alarme. */
    internal fun starting(events: List<CalendarEvent>, now: Long): List<CalendarEvent> =
        events.filter { abs(now - it.start) <= 10 * MINUTE && it.start <= now + MINUTE && it.end > now }

    internal suspend fun ask(context: Context, now: Long = System.currentTimeMillis()) {
        val settings = context.app.repository.settings
        if (settings.settings.first().askToRecord && allowed(context) && !RecordingManager.state.value.isRecording) {
            starting(context.app.calendar.upcoming(), now)
                .filter { settings.markAsked("${it.id}-${it.start}") }
                .forEach { notify(context, it, now) }
        }
        reschedule(context, now)
    }

    fun dismiss(context: Context, eventId: Long) =
        context.getSystemService(NotificationManager::class.java).cancel(TAG, eventId.toInt())

    private const val TAG = "meeting"

    private fun notify(context: Context, event: CalendarEvent, now: Long) {
        val id = event.id.toInt()
        val flags = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        val record = PendingIntent.getActivity(context, id, RecordActivity.forEvent(context, event), flags)
        val open =
            PendingIntent.getActivity(
                context,
                id,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                flags,
            )
        val dismiss = PendingIntent.getBroadcast(context, id, MeetingReceiver.dismiss(context, event.id), flags)
        val notification =
            NotificationCompat
                .Builder(context, SnowflakesApp.MEETING_CHANNEL)
                .setSmallIcon(R.drawable.ic_launcher_monochrome)
                .setContentTitle(event.title)
                .setContentText("A reunião começou. Quer gravar?")
                .setCategory(NotificationCompat.CATEGORY_EVENT)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setTimeoutAfter(event.end - now)
                .setContentIntent(open)
                .addAction(0, "Gravar", record)
                .addAction(0, "Agora não", dismiss)
                .build()
        context.getSystemService(NotificationManager::class.java).notify(TAG, id, notification)
    }

    private fun alarm(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, MeetingReceiver::class.java).setAction(ASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

    /** Acorda quando o calendário muda, para valer também a reunião marcada em cima da hora. */
    private fun watchCalendar(context: Context) {
        val job =
            JobInfo
                .Builder(WATCH_JOB, ComponentName(context, CalendarWatchJob::class.java))
                .addTriggerContentUri(
                    JobInfo.TriggerContentUri(CalendarContract.CONTENT_URI, JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS),
                ).setTriggerContentUpdateDelay(5_000)
                .setTriggerContentMaxDelay(MINUTE)
                .build()
        context.getSystemService(JobScheduler::class.java).schedule(job)
    }
}

/** Recebe o alarme da reunião, o "Agora não" e o celular ligando. */
class MeetingReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == DISMISS) {
            MeetingReminder.dismiss(context, intent.getLongExtra(EVENT_ID, -1L))
            return
        }
        val pending = goAsync()
        context.app.appScope.launch {
            try {
                if (intent.action == MeetingReminder.ASK) MeetingReminder.ask(context) else MeetingReminder.reschedule(context)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val DISMISS = "com.snowflakes.notes.DISMISS_MEETING"
        private const val EVENT_ID = "event_id"

        fun dismiss(context: Context, eventId: Long): Intent =
            Intent(context, MeetingReceiver::class.java).setAction(DISMISS).putExtra(EVENT_ID, eventId)
    }
}

/** Dispara quando o calendário do aparelho muda. */
class CalendarWatchJob : JobService() {
    override fun onStartJob(params: JobParameters): Boolean {
        app.appScope.launch {
            // Um trabalho preso a uma mudança vale uma vez só: encerra este antes de marcar o próximo.
            jobFinished(params, false)
            MeetingReminder.reschedule(this@CalendarWatchJob)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean = false
}
