package dev.sebesta.dastlauncher.core.model

/*
 * Wallpaper dimming by time of day (eight-proposals batch f, the part that
 * does not exist yet: icon shape choice and custom font already ship).
 * Pure curve only — the Android layer applies the factor to its scrim and
 * recomputes on minute ticks or wallpaper change, never per frame.
 *
 * The curve eases with smoothstep at both edges of the night window, so the
 * wallpaper never steps and nothing moves linearly. Disabled, or outside
 * the window, the factor is exactly 0.
 */
data class WallpaperTimeDim(
    val enabled: Boolean = false,
    /** Strongest dimming, 0 = none to 1 = fully dimmed scrim. */
    val maxDim: Float = DEFAULT_MAX_DIM,
    val nightStartMinute: Int = DEFAULT_NIGHT_START,
    val nightEndMinute: Int = DEFAULT_NIGHT_END,
    /** Minutes over which dimming eases in and out at each edge. */
    val fadeMinutes: Int = DEFAULT_FADE_MINUTES,
) {
    init {
        require(maxDim in 0f..1f) { "maxDim out of range" }
        require(nightStartMinute in 0 until ModeSchedule.MINUTES_PER_DAY) { "nightStartMinute out of range" }
        require(nightEndMinute in 0 until ModeSchedule.MINUTES_PER_DAY) { "nightEndMinute out of range" }
        require(fadeMinutes in 0..MAX_FADE_MINUTES) { "fadeMinutes out of range" }
    }

    /** Dimming factor at [minute] of the local day, 0f to [maxDim]. */
    fun dimAt(minute: Int): Float {
        if (!enabled || minute !in 0 until ModeSchedule.MINUTES_PER_DAY) return 0f
        val depth = nightDepth(minute)
        if (depth <= 0) return 0f
        val eased = if (fadeMinutes == 0) {
            1f
        } else {
            smoothstep((depth.toFloat() / fadeMinutes).coerceIn(0f, 1f))
        }
        return maxDim * eased
    }

    /** Minutes into the night window, 0 outside it. Windows may cross midnight. */
    private fun nightDepth(minute: Int): Int {
        val length = windowLength()
        if (length == 0) return 0
        val offset = (minute - nightStartMinute + ModeSchedule.MINUTES_PER_DAY) %
            ModeSchedule.MINUTES_PER_DAY
        if (offset >= length) return 0
        // Depth from the nearer edge, so both edges fade symmetrically.
        return minOf(offset, length - offset)
    }

    private fun windowLength(): Int =
        (nightEndMinute - nightStartMinute + ModeSchedule.MINUTES_PER_DAY) %
            ModeSchedule.MINUTES_PER_DAY

    private fun smoothstep(x: Float): Float = x * x * (SMOOTHSTEP_A - SMOOTHSTEP_B * x)

    companion object {
        const val DEFAULT_MAX_DIM: Float = 0.35f
        const val DEFAULT_NIGHT_START: Int = 22 * 60
        const val DEFAULT_NIGHT_END: Int = 7 * 60
        const val DEFAULT_FADE_MINUTES: Int = 45
        const val MAX_FADE_MINUTES: Int = 240
        private const val SMOOTHSTEP_A: Float = 3f
        private const val SMOOTHSTEP_B: Float = 2f
    }
}
