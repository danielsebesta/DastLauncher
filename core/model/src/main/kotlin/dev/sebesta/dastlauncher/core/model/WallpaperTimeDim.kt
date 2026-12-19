package dev.sebesta.dastlauncher.core.model

data class WallpaperTimeDim(
    val enabled: Boolean = false,
    val maxDim: Float = DEFAULT_MAX_DIM,
    val nightStartMinute: Int = DEFAULT_NIGHT_START,
    val nightEndMinute: Int = DEFAULT_NIGHT_END,
    val fadeMinutes: Int = DEFAULT_FADE_MINUTES,
) {
    init {
        require(maxDim in 0f..1f) { "maxDim out of range" }
        require(nightStartMinute in 0 until ModeSchedule.MINUTES_PER_DAY) { "nightStartMinute out of range" }
        require(nightEndMinute in 0 until ModeSchedule.MINUTES_PER_DAY) { "nightEndMinute out of range" }
        require(fadeMinutes in 0..MAX_FADE_MINUTES) { "fadeMinutes out of range" }
    }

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

    private fun nightDepth(minute: Int): Int {
        val length = windowLength()
        if (length == 0) return 0
        val offset = (minute - nightStartMinute + ModeSchedule.MINUTES_PER_DAY) %
            ModeSchedule.MINUTES_PER_DAY
        if (offset >= length) return 0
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
