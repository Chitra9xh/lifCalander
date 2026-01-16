package com.BabyOPS.lifecalander

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.ceil
import kotlin.math.min

object WallpaperRenderer {

    fun generateBitmap(
        width: Int,
        height: Int,
        totalUnits: Int,
        ratings: Map<Int, Int>,
        palette: ColorPalette
    ): Bitmap


    {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.BLACK)

        val totalUnits = 100   // temporary, will become 365
        val aspectRatio = width.toFloat() / height.toFloat()

        // Decide columns based on screen shape
        val columns = when {
            aspectRatio > 0.7f -> 14
            else -> 10
        }

        val rows = ceil(totalUnits / columns.toFloat()).toInt()

        val safePadding = width * 0.08f
        val availableWidth = width - safePadding * 2
        val availableHeight = height - safePadding * 2

        val cellSize = min(
            availableWidth / columns,
            availableHeight / rows
        )

        val radius = cellSize * 0.30f
        val spacing = cellSize

        val gridWidth = columns * spacing
        val gridHeight = rows * spacing

        val startX = (width - gridWidth) / 2f + spacing / 2f
        val startY = (height - gridHeight) / 2f + spacing / 2f

        val paint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = radius * 0.15f
            color = Color.WHITE
        }

        for (i in 0 until totalUnits) {
            val row = i / columns
            val col = i % columns

            val cx = startX + col * spacing
            val cy = startY + row * spacing

            val rating = ratings[i] ?: 0

            if (rating > 0) {
                paint.style = Paint.Style.FILL
                paint.color = RatingColors.colorFor(rating)
                canvas.drawCircle(cx, cy, radius, paint)
            }


            paint.style = Paint.Style.STROKE
            paint.color = Color.WHITE
            canvas.drawCircle(cx, cy, radius, paint)
        }


        return bitmap
    }
}
