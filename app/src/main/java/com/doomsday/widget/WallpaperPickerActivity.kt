package com.doomsday.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast

class WallpaperPickerActivity : Activity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val pickerIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        startActivityForResult(pickerIntent, REQUEST_PICK_WALLPAPER)
    }

    @Deprecated("Deprecated in Android, retained for compatibility with the minimum SDK.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_PICK_WALLPAPER) return

        val uri: Uri? = data?.data
        if (resultCode == RESULT_OK && uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
                    .edit()
                    .putString("$WALLPAPER_URI_PREFIX$appWidgetId", uri.toString())
                    .apply()
                DoomsdayWidget.updateWidget(this, appWidgetId)
            } catch (exception: SecurityException) {
                Log.e(TAG, "Unable to retain access to selected wallpaper", exception)
                Toast.makeText(this, "Couldn't use that image. Please choose another.", Toast.LENGTH_LONG)
                    .show()
            }
        }
        finish()
    }

    companion object {
        private const val REQUEST_PICK_WALLPAPER = 1
        private const val PREFERENCES_NAME = "doomsday_widget_preferences"
        private const val WALLPAPER_URI_PREFIX = "wallpaper_uri_"
        private const val TAG = "WallpaperPicker"
    }
}
