package com.snowflakes.notes

import com.snowflakes.notes.ai.Prompts
import com.snowflakes.notes.data.BuiltInTemplates
import com.snowflakes.notes.data.Meeting
import com.snowflakes.notes.data.Moments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class MomentsTest {
    private val transcript =
        """
        [10:00:00] bom dia a todos
        [10:04:35] o orçamento foi aprovado
        [10:05:00] Momento importante
        [10:05:08] entrega até sexta
        [10:05:20] outro assunto
        """.trimIndent() + "\n"

    @Test fun marksAndWhatWasSaidAround() {
        val lines = Moments.lines(transcript)
        assertEquals(listOf(false, false, true, false, false), lines.map { it.mark })
        assertEquals("o que terminou pouco antes e o que estava em curso", listOf(false, true, false, true, false), lines.map { it.near })
        assertEquals(transcript.trimEnd(), lines.joinToString("\n") { it.text })
    }

    @Test fun worksAcrossMidnightAndWithEditedText() {
        val night = Moments.lines("[23:59:50] fechamos\n[00:00:05] Momento importante")
        assertTrue(night[0].near)
        assertEquals("texto sem horário não atrapalha", 2, Moments.lines("colado à mão\n[10:00:00] Momento importante").size)
        assertTrue(Moments.lines("").none { it.mark || it.near })
    }

    @Test fun talkingAboutItIsNotAMark() {
        assertFalse(Moments.has("[10:00:00] este é um Momento importante para nós"))
        assertTrue(Moments.has("[09:59:00] oi\n" + Moments.line(Date())))
        assertEquals(1, Moments.count(transcript))
    }

    @Test fun promptExplainsMarksOnlyWhenThereAreSome() {
        val template = BuiltInTemplates.all.first()
        val marked = Prompts.enhanceForSharing(Meeting(transcript = transcript), template, "")
        val plain = Prompts.enhanceForSharing(Meeting(transcript = "[10:00:00] oi"), template, "")
        assertTrue("é prioridade" in marked)
        assertFalse("é prioridade" in plain)
    }
}
