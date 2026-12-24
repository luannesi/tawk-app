package com.snowflakes.notes.recording

import android.content.Context
import android.content.Intent
import br.luan.familia.QuickWidget
import com.snowflakes.notes.R

/**
 * Widget "Gravar reunião": um toque abre uma nota nova e já começa a transcrever. Durante a gravação, o símbolo fica cheio
 * e o toque abre a nota em andamento.
 */
class RecordWidget : QuickWidget(R.drawable.widget_record, R.drawable.widget_record_on) {
    override fun isOn(context: Context) = RecordingManager.state.value.isRecording

    override fun target(context: Context, widgetId: Int): Intent = Intent(context, RecordActivity::class.java)

    override fun description(context: Context, widgetId: Int): String =
        context.getString(if (isOn(context)) R.string.widget_recording else R.string.widget_record)
}
