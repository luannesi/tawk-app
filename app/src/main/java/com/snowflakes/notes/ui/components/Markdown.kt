package com.snowflakes.notes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

/** Renderizador simples de Markdown: títulos, listas, negrito. */
@Composable
fun MarkdownText(markdown: String, modifier: Modifier = Modifier) {
    SelectionContainer(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            markdown.lines().forEach { raw ->
                val line = raw.trimEnd()
                val trimmed = line.trimStart()
                val indent = (line.length - trimmed.length) / 2
                when {
                    trimmed.isEmpty() -> Spacer(Modifier.height(4.dp))
                    trimmed.startsWith("### ") ->
                        Text(
                            inline(trimmed.removePrefix("### ")),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    trimmed.startsWith("## ") ->
                        Text(
                            inline(trimmed.removePrefix("## ")),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    trimmed.startsWith("# ") ->
                        Text(
                            inline(trimmed.removePrefix("# ")),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(top = 10.dp),
                        )
                    trimmed.startsWith("- ") || trimmed.startsWith("* ") ||
                        trimmed.startsWith("- [ ] ") || trimmed.startsWith("- [x] ") -> {
                        val content = trimmed.drop(2)
                        val (bullet, text) =
                            when {
                                content.startsWith("[ ] ") -> "☐" to content.drop(4)
                                content.startsWith("[x] ") -> "☑" to content.drop(4)
                                else -> "•" to content
                            }
                        Row(Modifier.padding(start = (indent * 16).dp)) {
                            Text(bullet, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.width(8.dp))
                            Text(inline(text), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    else -> Text(inline(trimmed), style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

private fun inline(text: String): AnnotatedString =
    buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            if (text.startsWith("**", i)) {
                val end = text.indexOf("**", i + 2)
                if (end > i + 2) {
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                    continue
                }
            }
            append(text[i])
            i++
        }
    }
