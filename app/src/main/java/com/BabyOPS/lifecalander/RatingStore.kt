package com.BabyOPS.lifecalander

import android.content.Context

object RatingStore {

    private const val PREFS = "life_calendar_ratings"

    fun getRating(context: Context, date: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(date, 0)
    }

    fun setRating(context: Context, date: String, rating: Int) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putInt(date, rating).apply()
    }
}
