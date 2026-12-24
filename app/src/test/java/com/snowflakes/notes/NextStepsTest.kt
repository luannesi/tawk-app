package com.snowflakes.notes

import com.snowflakes.notes.data.NextSteps
import org.junit.Assert.assertEquals
import org.junit.Test

class NextStepsTest {
    @Test fun onlyTheTasksGoToTheList() {
        val notes =
            "## Resumo\n- falamos do prazo\n\n## Próximos passos\n" +
                "- **Ana**: enviar proposta\n2. marcar visita\n\n## Dúvidas\n- custo"
        assertEquals("- Ana: enviar proposta\n- marcar visita", NextSteps.find(notes))
    }

    @Test fun withoutThatHeadingEverythingListedGoes() {
        assertEquals("- pão\n- leite", NextSteps.find("compras\n- pão\n* leite"))
        assertEquals("ligar para a Ana", NextSteps.find("ligar para a Ana"))
    }
}
