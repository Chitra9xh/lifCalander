package com.BabyOPS.lifecalander

import android.graphics.Color

object RatingColors {

    fun colorFor(rating: Int): Int {
        return when (rating) {
            1 -> Color.rgb(183, 28, 28)     // muted red
            2 -> Color.rgb(255, 193, 7)     // amber
            3 -> Color.rgb(76, 175, 80)     // green
            4 -> Color.rgb(33, 150, 243)    // blue
            else -> Color.LTGRAY            // unrated
        }
    }
}
