package com.doomsday.widget

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper

class CountdownUpdateService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val updateTask = object : Runnable {
        override fun run() {
            val widgetIds = AppWidgetManager.getInstance(this@CountdownUpdateService)
                .getAppWidgetIds(ComponentName(this@CountdownUpdateService, DoomsdayWidget::class.java))
            if (widgetIds.isEmpty() || DoomsdayWidget.isTargetReached()) {
                WidgetSettings.preferences(this@CountdownUpdateService).edit()
                    .putBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false)
                    .apply()
                DoomsdayWidget.updateCountdown(this@CountdownUpdateService, widgetIds)
                stopSelf()
                return
            }

            DoomsdayWidget.updateCountdown(this@CountdownUpdateService, widgetIds)
            handler.postDelayed(this, UPDATE_INTERVAL_MILLIS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notificationBuilder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }
        val notification = notificationBuilder
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Doomsday countdown is live")
            .setContentText("Widget updates every second. Tap the widget button to stop.")
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        handler.removeCallbacks(updateTask)
        updateTask.run()
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacks(updateTask)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Live countdown",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    companion object {
        private const val CHANNEL_ID = "live_countdown"
        private const val NOTIFICATION_ID = 1
        private const val UPDATE_INTERVAL_MILLIS = 1_000L
    }
}
