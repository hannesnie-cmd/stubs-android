package com.hannes.stubs.phone.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.hannes.stubs.phone.MainActivity
import com.hannes.stubs.phone.R
import com.hannes.stubs.phone.core.LiveCountdownManager
import com.hannes.stubs.phone.core.WidgetSnapshot

/**
 * Android Home-Screen Next Game widget (port of iOS `NextGameWidget.swift`).
 * Reads `WidgetSnapshot` from SharedPreferences; tapping opens the game briefing in Stubs.
 */
class NextGameWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val cn = ComponentName(context, NextGameWidgetProvider::class.java)
            val ids = runCatching { mgr.getAppWidgetIds(cn) }.getOrDefault(IntArray(0))
            for (id in ids) {
                updateWidget(context, mgr, id)
            }
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, widgetId: Int) {
            val snap = WidgetSnapshot.load(context)
            val views = RemoteViews(context.packageName, R.layout.widget_next_game)
            views.setTextViewText(R.id.widget_league, snap?.league?.ifBlank { "STUBS" } ?: "STUBS")
            views.setTextViewText(R.id.widget_title, snap?.title?.ifBlank { "Nothing today" } ?: "Nothing today")
            val time = snap?.timeLabel.orEmpty()
            views.setTextViewText(R.id.widget_time, time)
            views.setViewVisibility(R.id.widget_time, if (time.isNotBlank()) View.VISIBLE else View.GONE)
            views.setViewVisibility(R.id.widget_live_dot, if (snap?.isLive == true) View.VISIBLE else View.GONE)
            val bc = snap?.broadcaster.orEmpty()
            views.setTextViewText(R.id.widget_broadcaster, bc)
            views.setViewVisibility(R.id.widget_broadcaster, if (bc.isNotBlank()) View.VISIBLE else View.GONE)

            val launch = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                snap?.gameId?.let { putExtra(LiveCountdownManager.EXTRA_OPEN_GAME, it) }
            }
            val pi = PendingIntent.getActivity(
                context,
                widgetId,
                launch,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pi)
            runCatching { mgr.updateAppWidget(widgetId, views) }
        }
    }
}
