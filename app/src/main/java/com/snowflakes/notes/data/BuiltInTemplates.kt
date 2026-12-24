package com.snowflakes.notes.data

object BuiltInTemplates {
    val all =
        listOf(
            NoteTemplate(
                name = "Geral",
                builtIn = true,
                instructions =
                    """
                    Seções: ## Resumo (3 a 5 frases), ## Pontos discutidos (tópicos),
                    ## Decisões, ## Próximos passos (cada item com responsável e prazo quando citados).
                    """.trimIndent(),
            ),
            NoteTemplate(
                name = "1:1",
                builtIn = true,
                instructions =
                    """
                    Reunião individual entre gestor e liderado. Seções: ## Como a pessoa está,
                    ## Atualizações e conquistas, ## Bloqueios e preocupações, ## Feedback (dado e recebido),
                    ## Desenvolvimento de carreira, ## Próximos passos com responsáveis.
                    """.trimIndent(),
            ),
            NoteTemplate(
                name = "Vendas / Discovery",
                builtIn = true,
                instructions =
                    """
                    Chamada com cliente ou prospect. Seções: ## Contexto da empresa, ## Dores e necessidades,
                    ## Solução atual e concorrentes, ## Orçamento, autoridade, prazo, ## Objeções,
                    ## Próximos passos e compromissos de cada lado.
                    """.trimIndent(),
            ),
            NoteTemplate(
                name = "Entrevista de candidato",
                builtIn = true,
                instructions =
                    """
                    Entrevista de emprego. Seções: ## Resumo do candidato, ## Experiência relevante,
                    ## Pontos fortes (com evidências do que foi dito), ## Pontos de atenção,
                    ## Perguntas do candidato, ## Recomendação e próximos passos.
                    """.trimIndent(),
            ),
            NoteTemplate(
                name = "Standup",
                builtIn = true,
                instructions =
                    """
                    Daily do time. Para cada pessoa: ### Nome, com o que fez, o que vai fazer e bloqueios.
                    Termine com ## Bloqueios que precisam de ação e ## Combinados.
                    """.trimIndent(),
            ),
        )
}
