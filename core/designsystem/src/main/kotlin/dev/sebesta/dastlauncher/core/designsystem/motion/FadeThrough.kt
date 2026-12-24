package dev.sebesta.dastlauncher.core.designsystem.motion

object FadeThrough {
    private const val LEAVING_ENDS = 0.45f
    private const val ARRIVING_STARTS = 0.3f

    fun leaving(progress: Float): Float = (1f - progress / LEAVING_ENDS).coerceIn(0f, 1f)

    fun arriving(progress: Float): Float = ((progress - ARRIVING_STARTS) / (1f - ARRIVING_STARTS)).coerceIn(0f, 1f)
}
