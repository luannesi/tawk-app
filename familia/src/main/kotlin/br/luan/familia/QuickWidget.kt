package br.luan.familia

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.annotation.DrawableRes

/** Widget de um toque: o símbolo sobre fundo preto, e o toque abre a ação principal do app. */
abstract class QuickWidget(
    @param:DrawableRes private val icon: Int,
) : AppWidgetProvider() {
    /** O que o toque abre. */
    protected abstract fun target(context: Context, widgetId: Int): Intent

    /** O que o leitor de tela fala. */
    protected abstract fun description(context: Context, widgetId: Int): String

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id ->
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            val intent = target(context, id).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val views = RemoteViews(context.packageName, R.layout.familia_widget)
            views.setImageViewResource(R.id.familia_widget_icon, icon)
            views.setContentDescription(R.id.familia_widget, description(context, id))
            views.setOnClickPendingIntent(R.id.familia_widget, PendingIntent.getActivity(context, id, intent, flags))
            manager.updateAppWidget(id, views)
        }
    }
}
