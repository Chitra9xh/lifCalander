package com.BabyOPS.lifecalander

import android.content.Context

object UserPreferences {

    private const val PREFS = "life_calendar_user_prefs"

    private const val KEY_PALETTE = "palette"
    private const val KEY_TOTAL_DAYS = "total_days"
    private const val KEY_AUTOMATION = "automation"

    fun getPalette(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PALETTE, "slate")!!

    fun setPalette(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_PALETTE, value).apply()
    }

    fun getTotalDays(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_TOTAL_DAYS, 100)

    fun setTotalDays(context: Context, value: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_TOTAL_DAYS, value).apply()
    }

    fun isAutomationEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTOMATION, true)

    fun setAutomation(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTOMATION, enabled).apply()
    }
}
