package com.BabyOPS.lifecalander

data class RenderConfig(
    val gridShape: GridShape,
    val gridMetrics: GridMetrics
)

enum class GridShape {
    CIRCLE,
    SQUARE
}

data class GridMetrics(
    val sizeFactor: Float,
    val spacingFactor: Float
)
