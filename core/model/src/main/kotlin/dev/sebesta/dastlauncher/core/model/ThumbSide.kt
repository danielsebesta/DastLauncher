package dev.sebesta.dastlauncher.core.model

enum class ThumbSide {
    Left,
    Right,
    ;

    val inwardSign: Float
        get() = if (this == Right) -1f else 1f

    val edgeSign: Float
        get() = -inwardSign

    companion object {
        val Default: ThumbSide = Right
    }
}
