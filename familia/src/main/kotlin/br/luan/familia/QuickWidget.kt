package br.luan.familia

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.annotation.DrawableRes

/**
 * Widget de um toque: o símbolo sobre fundo preto, e o toque abre a ação principal do app. Com [iconOn], o símbolo muda
 * enquanto [isOn] for verdadeiro; o app chama [refresh] quando o estado muda.
 */
abstract class QuickWidget(
    @param:DrawableRes private val icon: Int,
    @param:DrawableRes private val iconOn: Int = icon,
) : AppWidgetProvider() {
    /** O que o toque abre. */
    protected abstract fun target(context: Context, widgetId: Int): Intent

    /** O que o leitor de tela fala. */
    protected abstract fun description(context: Context, widgetId: Int): String

    protected open fun isOn(context: Context): Boolean = false

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val intent = target(context, id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val views = RemoteViews(context.packageName, R.layout.familia_widget)
            views.setImageViewResource(R.id.familia_widget_icon, if (isOn(context)) iconOn else icon)
            views.setContentDescription(R.id.familia_widget, description(context, id))
            views.setOnClickPendingIntent(R.id.familia_widget, PendingIntent.getActivity(context, id, intent, flags))
            manager.updateAppWidget(id, views)
        }
    }

    fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(context, javaClass))
        if (ids.isNotEmpty()) onUpdate(context, manager, ids)
    }
}
