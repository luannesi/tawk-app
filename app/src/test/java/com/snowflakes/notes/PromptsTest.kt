package com.snowflakes.notes

import com.snowflakes.notes.ai.Prompts
import com.snowflakes.notes.data.AppMode
import com.snowflakes.notes.data.BuiltInTemplates
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.Settings
import com.snowflakes.notes.ui.components.meetingAsMarkdown
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptsTest {
    private val meeting = Meeting(title = "Planejamento", myNotes = "revisar prazo", transcript = "o prazo é sexta", attendees = "Ana")

    @Test fun promptCarriesNotesTranscriptAndTemplate() {
        val template = BuiltInTemplates.all.first()
        val text = Prompts.enhanceForSharing(meeting, template, userName = "Luan")
        listOf("Planejamento", "revisar prazo", "o prazo é sexta", "Ana", "Luan", template.instructions.lines().first())
            .forEach { assertTrue("faltou: $it", it in text) }
    }

    @Test fun emptyMaterialIsExplicit() {
        val text = Prompts.meetingMaterial(Meeting())
        assertTrue("(sem notas)" in text)
        assertTrue("(sem transcrição)" in text)
    }

    /** O modo Minimalista usa sempre este template. */
    @Test fun generalTemplateExists() = assertEquals(1, BuiltInTemplates.all.count { it.builtIn && it.name == "Geral" })

    @Test fun sharingLeavesTheTranscriptOutUnlessAsked() {
        assertFalse("o prazo é sexta" in meetingAsMarkdown(meeting, includeTranscript = false))
        assertTrue("o prazo é sexta" in meetingAsMarkdown(meeting, includeTranscript = true))
    }

    @Test fun startsInMinimalMode() = assertEquals(AppMode.MINIMAL, Settings().mode)
}
