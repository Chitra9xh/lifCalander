package com.BabyOPS.lifecalander

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import kotlin.math.ceil
import kotlin.math.min

object WallpaperRenderer {

    fun generateBitmap(
        width: Int,
        height: Int,
        totalUnits: Int,
        ratings: Map<Int, Int>,
        palette: ColorPalette,
        config: RenderConfig
    ): Bitmap {

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(palette.background)

        val aspectRatio = width.toFloat() / height.toFloat()
        val columns = if (aspectRatio > 0.7f) 14 else 10
        val rows = ceil(totalUnits / columns.toFloat()).toInt()

        val padding = width * 0.08f
        val availableWidth = width - padding * 2
        val availableHeight = height - padding * 2

        val cellSize = min(
            availableWidth / columns,
            availableHeight / rows
        )

        val radius = cellSize * config.gridMetrics.sizeFactor
        val spacing = cellSize * config.gridMetrics.spacingFactor

        val gridWidth = columns * spacing
        val gridHeight = rows * spacing

        val startX = (width - gridWidth) / 2f + spacing / 2f
        val startY = (height - gridHeight) / 2f + spacing / 2f

        val paint = Paint().apply {
            isAntiAlias = true
            strokeWidth = radius * 0.15f
        }

        fun drawCell(cx: Float, cy: Float) {
            when (config.gridShape) {
                GridShape.CIRCLE ->
                    canvas.drawCircle(cx, cy, radius, paint)

                GridShape.SQUARE ->
                    canvas.drawRect(
                        cx - radius,
                        cy - radius,
                        cx + radius,
                        cy + radius,
                        paint
                    )
            }
        }

        for (i in 0 until totalUnits) {
            val row = i / columns
            val col = i % columns

            val cx = startX + col * spacing
            val cy = startY + row * spacing

            val rating = ratings[i] ?: 0

            if (rating > 0) {
                paint.style = Paint.Style.FILL
                paint.color = palette.ratings[rating] ?: palette.outline
                drawCell(cx, cy)
            }

            paint.style = Paint.Style.STROKE
            paint.color = palette.outline
            drawCell(cx, cy)
        }

        return bitmap
    }
}
