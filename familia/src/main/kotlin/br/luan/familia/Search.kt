package br.luan.familia

import java.text.Normalizer

private val ACCENTS = Regex("\\p{M}")
private val SPACES = Regex("\\s+")
private const val EXCERPT = 160

/** Sem acento e em minúsculas, para comparar e buscar. */
fun plainText(text: String): String = Normalizer.normalize(text, Normalizer.Form.NFD).replace(ACCENTS, "").lowercase()

/** O pedaço de [text] em volta da busca, em uma linha; o começo dele, se a busca estiver vazia ou não aparecer. */
fun excerpt(text: String?, term: String): String? {
    val line = text?.replace(SPACES, " ")?.trim().orEmpty()
    if (line.isEmpty()) return null
    val word = plainText(term.trim()).substringBefore(' ')
    // Uma letra acentuada continua sendo uma letra só: as posições valem para os dois textos.
    val at = if (word.isEmpty()) 0 else plainText(line).indexOf(word).coerceAtLeast(0)
    val start = if (at < EXCERPT / 4) 0 else line.lastIndexOf(' ', at - EXCERPT / 8).coerceAtLeast(0)
    return (if (start > 0) "…" else "") + line.substring(start).trim().take(EXCERPT)
}
