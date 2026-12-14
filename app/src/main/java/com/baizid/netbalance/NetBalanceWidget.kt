package com.baizid.netbalance

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/** Home-screen widget: remaining data + session usage. */
class NetBalanceWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { id ->
            appWidgetManager.updateAppWidget(id, buildViews(context))
        }
    }

    companion object {
        fun buildViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_netbalance)
            val remaining = Prefs.remainingMb(context)
            views.setTextViewText(
                R.id.widget_remaining,
                if (remaining != null) "Remaining: ${formatMb(remaining)}"
                else "Remaining: not set"
            )
            val sessionBaseline = context
                .getSharedPreferences("data_monitor", Context.MODE_PRIVATE)
                .getLong("widget_session_baseline", -1)
            val session = if (sessionBaseline >= 0)
                (Prefs.mobileBytes() - sessionBaseline).coerceAtLeast(0) else 0
            views.setTextViewText(
                R.id.widget_session,
                "Session: ${formatBytes(session)}"
            )
            val intent = PendingIntent.getActivity(
                context, 0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_remaining, intent)
            return views
        }

        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, NetBalanceWidget::class.java)
            )
            ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
        }
    }
}
