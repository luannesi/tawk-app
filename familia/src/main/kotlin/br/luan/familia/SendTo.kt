package br.luan.familia

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/** Os apps da família que recebem algo de outro, e o que fazem com o que chega. */
enum class FamilyApp(
    val label: String,
    val id: String,
    val action: String,
    internal val icon: ImageVector,
    internal val text: Boolean,
    internal val image: Boolean,
) {
    KLIP("Klip", "br.luan.coletas", "Guardar nas coletas", AppIcons.ClipboardPaste, text = true, image = true),
    LYST("Lyst", "com.applistas", "Pôr em uma lista", AppIcons.List, text = true, image = false),
    TAWK("Tawk", "com.snowflakes.notes", "Criar uma nota", AppIcons.Mic, text = true, image = false),
    SKAN("Skan", "br.luan.scancam", "Digitalizar", AppIcons.Scan, text = false, image = true),
}

private const val TEST = ".teste"
private const val PLAIN = "text/plain"

/** Um app da família que pode receber o conteúdo: o arquivo ou, se ele não aceita o arquivo, [onlyText]. */
internal data class Target(
    val app: FamilyApp,
    val id: String,
    val onlyText: Boolean,
)

/**
 * Os apps da família instalados que servem para o conteúdo, menos o atual. A versão de teste conversa primeiro com as de
 * teste. [file] é o tipo do arquivo, ou nulo se for só texto.
 */
internal fun familyTargets(
    own: String,
    file: String?,
    hasText: Boolean,
    installed: (id: String, onlyText: Boolean) -> Boolean,
): List<Target> =
    FamilyApp.entries.filter { own.removeSuffix(TEST) != it.id }.mapNotNull { app ->
        val takesFile = file != null && file.startsWith("image/") && app.image
        if (!takesFile && !(hasText && app.text)) return@mapNotNull null
        val ids = if (own.endsWith(TEST)) listOf(app.id + TEST, app.id) else listOf(app.id, app.id + TEST)
        ids.firstOrNull { installed(it, !takesFile) }?.let { Target(app, it, !takesFile) }
    }

private fun textIntent(text: String?, subject: String?) =
    Intent(Intent.ACTION_SEND).setType(PLAIN).putExtra(Intent.EXTRA_TEXT, text).putExtra(Intent.EXTRA_SUBJECT, subject)

private fun fileIntent(files: List<Uri>, type: String): Intent {
    val send = Intent(if (files.size > 1) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).setType(type)
    if (files.size >
        1
    ) {
        send.putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(files))
    } else {
        send.putExtra(Intent.EXTRA_STREAM, files.first())
    }
    // Sem isto, o outro app recebe o endereço do arquivo, mas não consegue abrir.
    send.clipData = ClipData.newRawUri(null, files.first()).apply { files.drop(1).forEach { addItem(ClipData.Item(it)) } }
    return send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
}

/**
 * Envia texto ou arquivos. Mostra primeiro os apps da família instalados e, no fim, os outros do celular. Sem nenhum deles,
 * abre direto o menu do Android. Com arquivos, [text] é o que está escrito neles e vai aos apps que só aceitam texto.
 * [textFor] permite mandar a um app só a parte que interessa a ele.
 */
@Composable
fun SendTo(
    text: String?,
    subject: String? = null,
    files: List<Uri> = emptyList(),
    type: String = PLAIN,
    textFor: (FamilyApp) -> String? = { text },
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val main = remember(text, files) { if (files.isEmpty()) textIntent(text, subject) else fileIntent(files, type) }
    val targets =
        remember(main) {
            familyTargets(context.packageName, type.takeIf { files.isNotEmpty() }, !text.isNullOrBlank()) { id, onlyText ->
                val probe = if (onlyText) textIntent(text, subject) else Intent(main)
                context.packageManager.resolveActivity(probe.setPackage(id), 0) != null
            }
        }

    fun others() {
        context.startActivity(Intent.createChooser(main, null))
        onDismiss()
    }
    if (targets.isEmpty()) {
        LaunchedEffect(Unit) { others() }
        return
    }
    AppDialog("Enviar para", onDismiss, "Fechar", onDismiss, dismiss = null) {
        Column {
            targets.forEach { (app, id, onlyText) ->
                val summary = if (onlyText && files.isNotEmpty()) "${app.action} (só o texto)" else app.action
                ActionRow(app.label, {
                    val send = if (onlyText) textIntent(textFor(app), subject) else Intent(main)
                    context.startActivity(send.setPackage(id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    onDismiss()
                }, summary = summary, icon = app.icon, inset = 0.dp)
            }
            ThinDivider()
            ActionRow("Outros apps", ::others, icon = AppIcons.Share2, inset = 0.dp)
        }
    }
}
