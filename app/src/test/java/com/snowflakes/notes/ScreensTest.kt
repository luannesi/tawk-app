package com.snowflakes.notes

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import br.luan.familia.AppMode
import br.luan.familia.ThemeMode
import com.snowflakes.notes.data.Meeting
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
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
            app.repository.createMeeting(Meeting(title = "Planejamento", myNotes = "Revisar o prazo", transcript = "o prazo é sexta"))
        }

    // Um teste só: o banco e as configurações ficam em memória entre os testes.
    @Test fun allModes() {
        waitText("Suas notas")
        addMeeting()
        waitText("Planejamento")
        assertEquals(0, count("Pastas"))
        shot("2_minimalista")

        compose.onNodeWithText("Planejamento").performClick()
        waitText("Transcrição")
        assertEquals(0, count("Chat"))
        shot("6_nota_minimalista")
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitText("Suas notas")

        compose.onNodeWithContentDescription("Ajustes").performClick()
        waitText("Modo de uso")
        assertEquals(0, count("Notas com IA"))
        shot("4_ajustes")
        compose.onNodeWithText(AppMode.ULTRA.label).performClick()
        compose.onNodeWithContentDescription("Voltar").performClick()
        waitFor("botão de gravar") { described("Gravar e transcrever") == 1 }
        assertEquals(0, described("Buscar"))
        shot("1_ultra")

        runBlocking {
            app.repository.settings.setMode(AppMode.FULL)
            app.repository.settings.setTheme(ThemeMode.DARK)
        }
        waitText("Pastas")
        shot("3_avancado_escuro")
        compose.onNodeWithContentDescription("Ajustes").performClick()
        waitText("Notas com IA")
        shot("5_ajustes_avancado_escuro")
    }

    private fun described(text: String) = compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().size

    private fun shot(name: String) {
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        compose.runOnUiThread { view.draw(Canvas(bitmap)) }
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
