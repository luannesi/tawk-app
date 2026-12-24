package com.snowflakes.notes

import android.content.ComponentName
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.test.platform.app.InstrumentationRegistry
import br.luan.familia.AppMode
import br.luan.familia.ThemeMode
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.recording.RecordingManager
import com.snowflakes.notes.recording.RecordingState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog
import java.io.File

/** Abre o app de verdade nos três modos e salva imagens das telas para revisão. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h851dp-xhdpi")
class ScreensTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = compose.activity.application as SnowflakesApp

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun waitFor(what: String, condition: () -> Boolean) =
        try {
            compose.waitUntil(15_000, condition)
        } catch (e: Throwable) {
            throw AssertionError("Não apareceu: $what\n" + compose.onAllNodes(isRoot()).printToString(maxDepth = 40), e)
        }

    private fun waitText(text: String) = waitFor(text) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun addMeeting() =
        runBlocking {
            app.repository.createMeeting(Meeting(title = "Planejamento", myNotes = "Revisar o prazo", transcript = TRANSCRIPT))
        }

    // Um teste só: o banco e as configurações ficam em memória entre os testes.
    @Test fun allModes() {
        waitText("Nenhuma nota ainda")
        addMeeting()
        waitText("Hoje")
        waitText("Planejamento")
        assertEquals(0, count("Criar pasta"))
        shot("2_minimal")

        compose.onNodeWithText("Planejamento").performClick()
        waitText("Transcrição")
        assertEquals(0, count("Chat"))
        shot("6_nota_minimal")

        // Durante a gravação aparece o botão de marcar, e a transcrição destaca o momento.
        RecordingManager.set(RecordingState(meetingId = 1, partial = "e a revisão fica com"))
        waitFor("marcar") { described("Marcar momento importante (1 até agora)") == 1 }
        compose.onNodeWithText("Transcrição").performClick()
        waitText("e a revisão fica com")
        shot("7_gravando_com_momento")
        RecordingManager.set(RecordingState())
        waitText("Transcrever")
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitText("Hoje")

        // Um texto mandado por outro app vira uma nota, com o assunto como título.
        val sent =
            Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, "Visita")
                .putExtra(Intent.EXTRA_TEXT, "## Próximos passos\n- ligar para a Ana\n\n## Dúvidas\n- custo")
        compose.runOnUiThread { InstrumentationRegistry.getInstrumentation().callActivityOnNewIntent(compose.activity, sent) }
        waitText("Visita")

        // Com o Lyst instalado, ele aparece em Enviar para e recebe só os próximos passos.
        val lyst = ComponentName("com.applistas", "com.applistas.MainActivity")
        shadowOf(app.packageManager).run {
            addActivityIfNotPresent(lyst)
            addIntentFilterForActivity(
                lyst,
                IntentFilter(Intent.ACTION_SEND).apply {
                    addCategory(Intent.CATEGORY_DEFAULT)
                    addDataType("text/plain")
                },
            )
        }
        compose.onNodeWithContentDescription("Compartilhar").performClick()
        compose.onNodeWithText("Só as notas").performClick()
        waitText("Pôr em uma lista")
        val dialog = checkNotNull(ShadowDialog.getLatestDialog().window).decorView
        shot("8_enviar_para", dialog)
        compose.onNodeWithText("Lyst").performClick()
        val started = shadowOf(app).nextStartedActivity
        assertEquals("com.applistas", started.`package`)
        assertEquals("- ligar para a Ana", started.getStringExtra(Intent.EXTRA_TEXT))
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitText("Hoje")

        // A busca é na própria tela, dentro das notas também.
        compose.onNode(hasSetTextAction()).performTextInput("sexta")
        waitFor("trecho achado") { compose.onAllNodesWithText("o prazo é sexta", substring = true).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Limpar a busca").performClick()
        waitText("Hoje")

        compose.onNodeWithContentDescription("Ajustes").performClick()
        waitText("Modo de uso")
        assertEquals(0, count("Notas com IA"))
        shot("4_ajustes")
        compose.onNodeWithText("Cópia no GitHub").performScrollTo().performClick()
        waitText("3. Preencher aqui")
        shot("10_copia")
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitText("Modo de uso")
        compose.onNodeWithText(AppMode.ULTRA.label).performClick()
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitText("Última nota")
        assertEquals("sem busca no Zen", 0, count("Buscar"))
        shot("1_zen")

        runBlocking {
            app.repository.settings.setMode(AppMode.FULL)
            app.repository.settings.setTheme(ThemeMode.DARK)
        }
        waitText("Criar pasta")
        shot("3_pro_escuro")
        compose.onNodeWithContentDescription("Ajustes").performClick()
        waitText("Notas com IA")
        shot("5_ajustes_pro_escuro")
    }

    private companion object {
        const val TRANSCRIPT =
            "[10:00:00] bom dia a todos\n[10:04:35] o orçamento foi aprovado\n[10:05:00] Momento importante\n" +
                "[10:05:08] o prazo é sexta\n[10:05:20] outro assunto\n"
    }

    private fun described(text: String) = compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().size

    private fun shot(name: String, view: View = compose.activity.window.decorView) {
        compose.waitForIdle()
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
