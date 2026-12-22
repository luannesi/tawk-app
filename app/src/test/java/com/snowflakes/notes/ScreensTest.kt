package com.snowflakes.notes

import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.snowflakes.notes.data.AppMode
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

/** Abre o app de verdade nos dois modos e salva imagens das telas para revisão. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w393dp-h851dp-xhdpi")
class ScreensTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = compose.activity.application as SnowflakesApp

    private fun count(text: String) = compose.onAllNodesWithText(text).fetchSemanticsNodes().size

    private fun waitText(text: String) = compose.waitUntil(10_000) { count(text) > 0 }

    private fun addMeeting() = runBlocking {
        app.repository.createMeeting(Meeting(title = "Planejamento", myNotes = "Revisar o prazo", transcript = "o prazo é sexta"))
    }

    @Test fun minimal() {
        waitText("Suas notas")
        addMeeting()
        waitText("Planejamento")
        assertEquals(0, count("Pastas"))
        shot("minimalista")
        compose.onNodeWithText("Planejamento").performClick()
        waitText("Transcrição")
        assertEquals(0, count("Chat"))
        shot("minimalista_nota")
    }

    @Test fun settings() {
        waitText("Suas notas")
        compose.onNodeWithContentDescription("Configurações").performClick()
        waitText("Modo de uso")
        assertEquals(0, count("IA"))
        shot("minimalista_configuracoes")
    }

    @Test @Config(qualifiers = "+night") fun fullInDark() {
        waitText("Suas notas")
        addMeeting()
        runBlocking { app.repository.settings.setMode(AppMode.FULL) }
        waitText("Pastas")
        shot("completo_escuro")
        assertEquals(1, compose.onAllNodesWithContentDescription("Nova nota").fetchSemanticsNodes().size)
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val dir = File("build/screenshots").apply { mkdirs() }
        File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
