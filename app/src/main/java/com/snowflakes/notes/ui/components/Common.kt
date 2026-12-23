package com.snowflakes.notes.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.luan.familia.Familia
import br.luan.familia.LineIcon
import br.luan.familia.Space
import br.luan.familia.ThinDivider
import com.snowflakes.notes.data.Meeting
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ptBR = Locale("pt", "BR")

fun formatDateTime(millis: Long): String = SimpleDateFormat("EEE, d 'de' MMM · HH:mm", ptBR).format(Date(millis))

fun formatTime(millis: Long): String = SimpleDateFormat("HH:mm", ptBR).format(Date(millis))

/** Primeira linha com texto da nota; nulo se estiver vazia. */
fun Meeting.preview(): String? =
    enhancedNotes
        .ifBlank { myNotes }
        .ifBlank { transcript }
        .lineSequence()
        .map { it.trim().trimStart('#', '-', '*', ' ') }
        .firstOrNull { it.isNotBlank() }

@Composable
fun MeetingRow(meeting: Meeting, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Space.screen, vertical = Space.m),
    ) {
        Text(
            meeting.title.ifBlank { "Sem título" },
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        val preview = meeting.preview()
        Text(
            buildString {
                append(formatDateTime(meeting.startedAt ?: meeting.createdAt))
                if (preview != null) append(" · ").append(preview)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    ThinDivider(Modifier.padding(horizontal = Space.screen))
}

/** Ação principal da tela, flutuando na zona do polegar. */
@Composable
fun MainAction(icon: ImageVector, description: String, onClick: () -> Unit) {
    val t = Familia.tokens
    FloatingActionButton(
        onClick = onClick,
        shape = CircleShape,
        containerColor = t.accent,
        contentColor = t.onAccent,
        elevation = FloatingActionButtonDefaults.elevation(6.dp, 6.dp, 6.dp, 6.dp),
    ) { LineIcon(icon, description, tint = t.onAccent) }
}

/** Texto da reunião em Markdown, usado para compartilhar e exportar. */
fun meetingAsMarkdown(meeting: Meeting, includeTranscript: Boolean): String =
    buildString {
        appendLine("# ${meeting.title.ifBlank { "Reunião" }}")
        appendLine(formatDateTime(meeting.startedAt ?: meeting.createdAt))
        if (meeting.attendees.isNotBlank()) appendLine("Participantes: ${meeting.attendees}")
        appendLine()
        when {
            meeting.enhancedNotes.isNotBlank() -> appendLine(meeting.enhancedNotes)
            meeting.myNotes.isNotBlank() -> appendLine(meeting.myNotes)
        }
        if (includeTranscript && meeting.transcript.isNotBlank()) {
            appendLine()
            appendLine("## Transcrição")
            appendLine(meeting.transcript)
        }
    }

/** Abre a folha de compartilhamento do Android (Slack, Notion, e-mail, WhatsApp...). */
fun shareText(context: Context, subject: String, text: String) {
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
    context.startActivity(Intent.createChooser(send, "Compartilhar notas"))
}

fun copyText(context: Context, text: String) {
    val cm = context.getSystemService(ClipboardManager::class.java)
    cm.setPrimaryClip(ClipData.newPlainText("Notas", text))
    Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
}

const val CLAUDE_PACKAGE = "com.anthropic.claude"

/**
 * Envia o texto para o app Claude (usa o plano da pessoa, sem chave de API).
 * O texto também vai para a área de transferência, caso o app não preencha a mensagem sozinho.
 */
fun sendToClaudeApp(context: Context, text: String) {
    val cm = context.getSystemService(ClipboardManager::class.java)
    cm.setPrimaryClip(ClipData.newPlainText("Prompt para o Claude", text))
    val send =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
    try {
        context.startActivity(Intent(send).setPackage(CLAUDE_PACKAGE))
        Toast.makeText(context, "Enviado ao Claude. Se o texto não aparecer, é só colar.", Toast.LENGTH_LONG).show()
    } catch (e: android.content.ActivityNotFoundException) {
        Toast
            .makeText(
                context,
                "App Claude não encontrado. O texto foi copiado; escolha onde colar.",
                Toast.LENGTH_LONG,
            ).show()
        context.startActivity(Intent.createChooser(send, "Enviar para"))
    }
}

/** Texto atual da área de transferência, ou null. */
fun readClipboard(context: Context): String? {
    val cm = context.getSystemService(ClipboardManager::class.java)
    val clip = cm.primaryClip ?: return null
    if (clip.itemCount == 0) return null
    return clip
        .getItemAt(0)
        .coerceToText(context)
        ?.toString()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}
