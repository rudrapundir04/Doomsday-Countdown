package com.doomsday.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class DoomsdayWidget : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            val views = RemoteViews(context.packageName, R.layout.widget_doomsday)
            val remainingMillis = TARGET_TIME_MILLIS - System.currentTimeMillis()

            if (remainingMillis <= 0L) {
                views.setTextViewText(R.id.tv_title, "DOOMSDAY IS HERE")
                views.setTextViewText(R.id.tv_countdown, "00 : 00 : 00 : 00")
            } else {
                val totalMinutes = remainingMillis / MILLIS_PER_MINUTE
                val totalDays = totalMinutes / MINUTES_PER_DAY
                val months = totalDays / DAYS_PER_MONTH
                val days = totalDays % DAYS_PER_MONTH
                val hours = (totalMinutes % MINUTES_PER_DAY) / MINUTES_PER_HOUR
                val minutes = totalMinutes % MINUTES_PER_HOUR

                views.setTextViewText(R.id.tv_title, "DOOMSDAY IS COMING")
                views.setTextViewText(
                    R.id.tv_countdown,
                    String.format(Locale.US, "%02d : %02d : %02d : %02d", months, days, hours, minutes)
                )
            }

            val refreshIntent = Intent(context, DoomsdayWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, intArrayOf(appWidgetId))
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, refreshPendingIntent)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    companion object {
        private const val MILLIS_PER_MINUTE = 60_000L
        private const val MINUTES_PER_HOUR = 60L
        private const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR
        private const val DAYS_PER_MONTH = 30L

        private val TARGET_TIME_MILLIS: Long = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 18, 5, 0, 0)
        }.timeInMillis
    }
}
