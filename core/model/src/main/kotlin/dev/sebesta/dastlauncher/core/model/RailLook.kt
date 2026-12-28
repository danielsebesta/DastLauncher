package dev.sebesta.dastlauncher.core.model

data class RailLook(
    val letterSp: Int = DEFAULT_LETTER_SP,
    val spacingPercent: Int = DEFAULT_SPACING_PERCENT,
) {
    fun inRange(): RailLook = RailLook(
        letterSp = letterSp.coerceIn(LetterRange),
        spacingPercent = spacingPercent.coerceIn(SpacingRange),
    )

    companion object {
        const val DEFAULT_LETTER_SP = 14
        const val LETTER_STEP_SP = 1
        const val TIGHT_SPACING_PERCENT = 0
        const val FULL_SPACING_PERCENT = 100
        const val DEFAULT_SPACING_PERCENT = 15
        const val SPACING_STEP_PERCENT = 5

        val LetterRange = 10..24
        val SpacingRange = TIGHT_SPACING_PERCENT..FULL_SPACING_PERCENT

        fun ofNamedSize(name: String?, movedWithFinger: Boolean = false): RailLook = RailLook(
            letterSp = when (name?.lowercase()) {
                "compact" -> 15
                "large" -> 23
                else -> DEFAULT_LETTER_SP
            },
            spacingPercent = when {
                movedWithFinger -> TIGHT_SPACING_PERCENT
                name?.lowercase() in setOf("compact", "large") -> FULL_SPACING_PERCENT
                else -> DEFAULT_SPACING_PERCENT
            },
        )
    }
}
