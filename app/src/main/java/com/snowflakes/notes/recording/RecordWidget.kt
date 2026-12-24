package com.snowflakes.notes.recording

import android.content.Context
import android.content.Intent
import br.luan.familia.QuickWidget
import com.snowflakes.notes.R

/** Widget "Gravar reunião": um toque abre uma nota nova e já começa a transcrever. */
class RecordWidget : QuickWidget(R.drawable.widget_record) {
    override fun target(context: Context, widgetId: Int): Intent = Intent(context, RecordActivity::class.java)

    override fun description(context: Context, widgetId: Int): String = context.getString(R.string.widget_record)
}
