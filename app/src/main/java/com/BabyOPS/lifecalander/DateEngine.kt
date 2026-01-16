package com.BabyOPS.lifecalander

import android.content.Context
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object DateEngine {

    private const val PREFS = "life_calendar_prefs"
    private const val START_DATE_KEY = "start_date"

    fun getOrCreateStartDate(context: Context): LocalDate {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        val stored = prefs.getString(START_DATE_KEY, null)
        return if (stored != null) {
            LocalDate.parse(stored)
        } else {
            val today = LocalDate.now()
            prefs.edit().putString(START_DATE_KEY, today.toString()).apply()
            today
        }
    }

    fun getDayIndex(startDate: LocalDate, today: LocalDate = LocalDate.now()): Int {
        return ChronoUnit.DAYS.between(startDate, today).toInt()
    }
}
