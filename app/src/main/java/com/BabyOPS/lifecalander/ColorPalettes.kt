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
        outline = Color.parseColor("#4A5C6A"),
        ratings = mapOf(
            1 to Color.parseColor("#11212D"),
            2 to Color.parseColor("#253745"),
            3 to Color.parseColor("#4A5C6A"),
            4 to Color.parseColor("#9BA8AB")
        )
    )

    val classic = ColorPalette(
        background = Color.BLACK,
        outline = Color.DKGRAY,
        ratings = mapOf(
            1 to Color.RED,
            2 to Color.YELLOW,
            3 to Color.GREEN,
            4 to Color.BLUE
        )
    )

    val github = ColorPalette(
        background = Color.parseColor("#0d1117"),
        outline = Color.parseColor("#30363d"),
        ratings = mapOf(
            1 to Color.parseColor("#161b22"),
            2 to Color.parseColor("#0e4429"),
            3 to Color.parseColor("#006d32"),
            4 to Color.parseColor("#26a641")
        )
    )

}
