package com.doomsday.widget

import android.content.Context
import android.content.SharedPreferences

internal object WidgetSettings {
    const val LIVE_TIMER_ENABLED = "live_timer_enabled"
    const val WALLPAPER_URI_PREFIX = "wallpaper_uri_"

    fun preferences(context: Context): SharedPreferences =
        context.getSharedPreferences("doomsday_widget_preferences", Context.MODE_PRIVATE)
}
