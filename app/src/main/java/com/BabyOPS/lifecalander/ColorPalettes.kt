package com.BabyOPS.lifecalander

import android.graphics.Color

data class ColorPalette(
    val background: Int,
    val outline: Int,
    val ratings: Map<Int, Int>
)

object ColorPalettes {

    val slate = ColorPalette(
        background = Color.parseColor("#06141B"),
        outline = Color.parseColor("#CCD0CF"),
        ratings = mapOf(
            1 to Color.parseColor("#11212D"),
            2 to Color.parseColor("#253745"),
            3 to Color.parseColor("#4A5C6A"),
            4 to Color.parseColor("#9BA8AB")
        )
    )

    val classic = ColorPalette(
        background = Color.BLACK,
        outline = Color.WHITE,
        ratings = mapOf(
            1 to Color.rgb(183, 28, 28),
            2 to Color.rgb(255, 193, 7),
            3 to Color.rgb(76, 175, 80),
            4 to Color.rgb(33, 150, 243)
        )
    )
}
