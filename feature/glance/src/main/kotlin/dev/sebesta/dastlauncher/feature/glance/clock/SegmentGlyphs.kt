package dev.sebesta.dastlauncher.feature.glance.clock

internal enum class Segment { Top, UpperRight, LowerRight, Bottom, LowerLeft, UpperLeft, Middle }

internal object SegmentGlyphs {
    const val DIGIT_WIDTH = 0.54f
    const val COLON_WIDTH = 0.13f
    const val GAP = 0.15f
    const val SLANT = 0.1f

    private const val RADIX = 10

    private val lit: List<Set<Segment>> = listOf(
        "ABCDEF",
        "BC",
        "ABGED",
        "ABGCD",
        "FGBC",
        "AFGCD",
        "AFGEDC",
        "ABC",
        "ABCDEFG",
        "ABCDFG",
    ).map { letters -> letters.map { Segment.entries[it - 'A'] }.toSet() }

    fun isDigit(char: Char): Boolean = Character.digit(char, RADIX) >= 0

    fun isLit(char: Char?, segment: Segment): Boolean {
        val digit = char?.let { Character.digit(it, RADIX) } ?: return false
        return digit >= 0 && segment in lit[digit]
    }

    fun widthOf(char: Char): Float = if (isDigit(char)) DIGIT_WIDTH else COLON_WIDTH

    fun widthOf(text: String): Float =
        if (text.isEmpty()) 0f else text.sumOf { widthOf(it).toDouble() }.toFloat() + GAP * (text.length - 1) + SLANT

    fun leavingChar(text: String, leaving: String?, index: Int): Char? =
        leaving?.getOrNull(leaving.length - (text.length - index))
}
