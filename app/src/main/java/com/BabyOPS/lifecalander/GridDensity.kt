package com.BabyOPS.lifecalander

enum class GridDensity {
    COMPACT,
    BALANCED,
    SPACIOUS,
    SUPERCOMPACT
}

fun GridDensity.toMetrics(): GridMetrics =
    when (this) {
        GridDensity.COMPACT ->
            GridMetrics(sizeFactor = 0.30f, spacingFactor = 0.85f)

        GridDensity.BALANCED ->
            GridMetrics(sizeFactor = 0.35f, spacingFactor = 1.00f)

        GridDensity.SPACIOUS ->
            GridMetrics(sizeFactor = 0.40f, spacingFactor = 1.15f)

        GridDensity.SUPERCOMPACT ->
            GridMetrics(sizeFactor = 0.25f, spacingFactor = 0.65f)
    }
