package com.doomsday.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import android.widget.RemoteViews
import java.io.IOException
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
            updateWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        if (AppWidgetManager.getInstance(context)
                .getAppWidgetIds(ComponentName(context, DoomsdayWidget::class.java))
                .isEmpty()
        ) {
            context.stopService(Intent(context, CountdownUpdateService::class.java))
            WidgetSettings.preferences(context).edit()
                .putBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false)
                .apply()
        }
    }

    companion object {
        private const val MILLIS_PER_SECOND = 1_000L
        private const val SECONDS_PER_MINUTE = 60L
        private const val MINUTES_PER_HOUR = 60L
        private const val HOURS_PER_DAY = 24L
        private const val DAYS_PER_MONTH = 30L
        private const val MAX_WALLPAPER_DIMENSION = 400

        private val TARGET_TIME_MILLIS: Long = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 18, 5, 0, 0)
        }.timeInMillis

        fun updateWidget(context: Context, appWidgetId: Int) {
            updateWidget(context, AppWidgetManager.getInstance(context), appWidgetId)
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_doomsday)
            setCountdownText(views)
            views.setTextViewText(
                R.id.tv_live_timer,
                if (WidgetSettings.preferences(context)
                        .getBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false)
                ) {
                    "LIVE TIMER ON"
                } else {
                    "START LIVE TIMER"
                }
            )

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

            val wallpaperIntent = Intent(context, WallpaperPickerActivity::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val wallpaperPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                wallpaperIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_change_wallpaper, wallpaperPendingIntent)

            val liveTimerIntent = Intent(context, LiveTimerActivity::class.java)
            val liveTimerPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + LIVE_TIMER_REQUEST_CODE_OFFSET,
                liveTimerIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.tv_live_timer, liveTimerPendingIntent)

            loadWallpaper(context, appWidgetId)?.let { bitmap ->
                views.setImageViewBitmap(R.id.widget_wallpaper, bitmap)
            }
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateCountdown(context: Context, appWidgetIds: IntArray) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            appWidgetIds.forEach { appWidgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_doomsday)
                setCountdownText(views)
                views.setTextViewText(
                    R.id.tv_live_timer,
                    if (WidgetSettings.preferences(context)
                            .getBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false)
                    ) {
                        "LIVE TIMER ON"
                    } else {
                        "START LIVE TIMER"
                    }
                )
                appWidgetManager.partiallyUpdateAppWidget(appWidgetId, views)
            }
        }

        fun isTargetReached(): Boolean = TARGET_TIME_MILLIS <= System.currentTimeMillis()

        private fun setCountdownText(views: RemoteViews) {
            val remainingMillis = TARGET_TIME_MILLIS - System.currentTimeMillis()

            if (remainingMillis <= 0L) {
                views.setTextViewText(R.id.tv_title, "DOOMSDAY IS HERE")
                setUnitValues(views, 0, 0, 0, 0, 0)
            } else {
                val totalSeconds = remainingMillis / MILLIS_PER_SECOND
                val totalMinutes = totalSeconds / SECONDS_PER_MINUTE
                val totalHours = totalMinutes / MINUTES_PER_HOUR
                val totalDays = totalHours / HOURS_PER_DAY
                val months = totalDays / DAYS_PER_MONTH
                val days = totalDays % DAYS_PER_MONTH
                val hours = totalHours % HOURS_PER_DAY
                val minutes = totalMinutes % MINUTES_PER_HOUR
                val seconds = totalSeconds % SECONDS_PER_MINUTE

                views.setTextViewText(R.id.tv_title, "DOOMSDAY IS COMING")
                setUnitValues(views, months, days, hours, minutes, seconds)
            }
        }

        private fun setUnitValues(
            views: RemoteViews,
            months: Long,
            days: Long,
            hours: Long,
            minutes: Long,
            seconds: Long
        ) {
            views.setTextViewText(R.id.tv_months, String.format(Locale.US, "%02d", months))
            views.setTextViewText(R.id.tv_days, String.format(Locale.US, "%02d", days))
            views.setTextViewText(R.id.tv_hours, String.format(Locale.US, "%02d", hours))
            views.setTextViewText(R.id.tv_minutes, String.format(Locale.US, "%02d", minutes))
            views.setTextViewText(R.id.tv_seconds, String.format(Locale.US, "%02d", seconds))
        }

        private fun loadWallpaper(context: Context, appWidgetId: Int): Bitmap? {
            val uriValue = WidgetSettings.preferences(context)
                .getString("${WidgetSettings.WALLPAPER_URI_PREFIX}$appWidgetId", null) ?: return null
            val uri = Uri.parse(uriValue)

            return try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                    Log.e(TAG, "Unable to read selected wallpaper dimensions for widget $appWidgetId")
                    return null
                }

                val sampleSize = (maxOf(bounds.outWidth, bounds.outHeight) / MAX_WALLPAPER_DIMENSION)
                    .coerceAtLeast(1)
                val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                } ?: return null
                val largestDimension = maxOf(decoded.width, decoded.height)
                if (largestDimension <= MAX_WALLPAPER_DIMENSION) {
                    decoded
                } else {
                    val scale = MAX_WALLPAPER_DIMENSION.toFloat() / largestDimension
                    Bitmap.createScaledBitmap(
                        decoded,
                        (decoded.width * scale).toInt().coerceAtLeast(1),
                        (decoded.height * scale).toInt().coerceAtLeast(1),
                        true
                    )
                }
            } catch (exception: IOException) {
                Log.e(TAG, "Unable to load selected wallpaper for widget $appWidgetId", exception)
                null
            } catch (exception: SecurityException) {
                Log.e(TAG, "No permission to read selected wallpaper for widget $appWidgetId", exception)
                null
            }
        }

        private const val TAG = "DoomsdayWidget"
        private const val LIVE_TIMER_REQUEST_CODE_OFFSET = 10_000
    }
}
