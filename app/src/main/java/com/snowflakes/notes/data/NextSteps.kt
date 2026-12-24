package com.snowflakes.notes.data

import br.luan.familia.plainText

/** Acha as tarefas dentro das notas de uma reunião, para mandá-las a uma lista. */
object NextSteps {
    private val HEADING = Regex("^#{1,6}\\s+(.+)$")
    private val WANTED = listOf("proximos passos", "acoes", "combinados", "tarefas", "pendencias", "to do")
    private val BULLET = Regex("^\\s*(?:[-*•]|\\d{1,3}[.)])\\s+")

    /**
     * Os itens sob os títulos de próximos passos. Sem um título desses, os itens de todas as notas; sem itens, o texto
     * inteiro, para a pessoa decidir.
     */
    fun find(notes: String): String {
        var inside = false
        val steps = mutableListOf<String>()
        val all = mutableListOf<String>()
        for (line in notes.lines()) {
            val heading = HEADING.find(line.trim())?.groupValues?.get(1)
            if (heading != null) {
                val plain = plainText(heading)
                inside = WANTED.any { it in plain }
            } else if (BULLET.containsMatchIn(line)) {
                val item = "- " + line.replaceFirst(BULLET, "").replace("**", "").trim()
                all += item
                if (inside) steps += item
            }
        }
        return steps.ifEmpty { all }.joinToString("\n").ifEmpty { notes }
    }
}
