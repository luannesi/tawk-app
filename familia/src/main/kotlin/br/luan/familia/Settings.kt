package br.luan.familia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Tela "Ajustes", igual em todos os apps: modo primeiro, aparência depois, o resto do app no meio. */
@Composable
fun SettingsPage(onBack: () -> Unit, title: String = "Ajustes", backLabel: String = "Voltar", content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxSize(), color = Familia.tokens.bg) {
        Column {
            AppTopBar(title, onBack = onBack, backLabel = backLabel)
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = Space.xxl),
                content = content,
            )
        }
    }
}

/** Escolha do modo. [summary] diz, em uma frase, o que muda neste app. */
@Composable
fun ModeSection(selected: AppMode?, onSelect: (AppMode) -> Unit, summary: (AppMode) -> String) {
    SectionLabel("Modo de uso")
    AppMode.entries.forEach { mode ->
        ChoiceRow(mode.label, selected == mode, { onSelect(mode) }, summary(mode))
    }
}

/** Escolha do tema: sistema, claro ou escuro. */
@Composable
fun ThemeSection(selected: ThemeMode, onSelect: (ThemeMode) -> Unit) {
    SectionLabel("Aparência")
    Row(Modifier.padding(horizontal = Space.screen), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        ThemeMode.entries.forEach { mode -> AppFilterChip(selected == mode, mode.label, { onSelect(mode) }) }
    }
}

/** Texto de apoio dentro dos ajustes. */
@Composable
fun SettingsNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = Familia.tokens.text2,
        modifier = modifier.padding(horizontal = Space.screen, vertical = Space.s),
    )
}
