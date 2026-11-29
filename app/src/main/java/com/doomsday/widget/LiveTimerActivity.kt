package com.doomsday.widget

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast

class LiveTimerActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferences = WidgetSettings.preferences(this)
        if (preferences.getBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false)) {
            preferences.edit().putBoolean(WidgetSettings.LIVE_TIMER_ENABLED, false).apply()
            stopService(Intent(this, CountdownUpdateService::class.java))
            updateWidgets()
            finish()
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
        } else {
            startLiveTimer()
        }
    }

    @Deprecated("Deprecated in Android, retained for compatibility with the minimum SDK.")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST_NOTIFICATIONS) return

        if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            startLiveTimer()
        } else {
            Toast.makeText(
                this,
                "Notification permission is needed to keep the live timer running.",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    private fun startLiveTimer() {
        WidgetSettings.preferences(this).edit()
            .putBoolean(WidgetSettings.LIVE_TIMER_ENABLED, true)
            .apply()
        val serviceIntent = Intent(this, CountdownUpdateService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        updateWidgets()
        finish()
    }

    private fun updateWidgets() {
        val ids = android.appwidget.AppWidgetManager.getInstance(this)
            .getAppWidgetIds(android.content.ComponentName(this, DoomsdayWidget::class.java))
        DoomsdayWidget.updateCountdown(this, ids)
    }

    companion object {
        private const val REQUEST_NOTIFICATIONS = 1
    }
}
