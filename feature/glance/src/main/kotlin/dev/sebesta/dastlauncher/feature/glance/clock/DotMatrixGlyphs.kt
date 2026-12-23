package dev.sebesta.dastlauncher.feature.glance.clock

internal object DotMatrixGlyphs {
    const val ROWS = 7
    const val DIGIT_COLUMNS = 5

    const val GLYPH_GAP = 1

    private const val DECIMAL = 10

    private val glyphs: Map<Char, List<String>> = mapOf(
        '0' to listOf(
            ".###.",
            "#...#",
            "#..##",
            "#.#.#",
            "##..#",
            "#...#",
            ".###.",
        ),
        '1' to listOf(
            "..#..",
            ".##..",
            "..#..",
            "..#..",
            "..#..",
            "..#..",
            ".###.",
        ),
        '2' to listOf(
            ".###.",
            "#...#",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            "#####",
        ),
        '3' to listOf(
            "#####",
            "...#.",
            "..#..",
            "...#.",
            "....#",
            "#...#",
            ".###.",
        ),
        '4' to listOf(
            "...#.",
            "..##.",
            ".#.#.",
            "#..#.",
            "#####",
            "...#.",
            "...#.",
        ),
        '5' to listOf(
            "#####",
            "#....",
            "####.",
            "....#",
            "....#",
            "#...#",
            ".###.",
        ),
        '6' to listOf(
            "..#..",
            ".#...",
            "#....",
            "####.",
            "#...#",
            "#...#",
            ".###.",
        ),
        '7' to listOf(
            "#####",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            ".#...",
            ".#...",
        ),
        '8' to listOf(
            ".###.",
            "#...#",
            "#...#",
            ".###.",
            "#...#",
            "#...#",
            ".###.",
        ),
        '9' to listOf(
            ".###.",
            "#...#",
            "#...#",
            ".####",
            "....#",
            "...#.",
            "..#..",
        ),
        ':' to listOf(
            ".",
            "#",
            "#",
            ".",
            "#",
            "#",
            ".",
        ),
        '.' to listOf(
            ".",
            ".",
            ".",
            ".",
            ".",
            "#",
            "#",
        ),
        '/' to listOf(
            "....#",
            "....#",
            "...#.",
            "..#..",
            ".#...",
            "#....",
            "#....",
        ),
        '-' to listOf(
            ".....",
            ".....",
            ".....",
            "#####",
            ".....",
            ".....",
            ".....",
        ),
        ' ' to listOf(
            "..",
            "..",
            "..",
            "..",
            "..",
            "..",
            "..",
        ),
    )

    fun glyph(char: Char): List<String>? = glyphs[char] ?: glyphs[asciiDigit(char)]

    private fun asciiDigit(char: Char): Char? = Character.digit(char, DECIMAL).takeIf { it >= 0 }?.digitToChar()

    fun columnsOf(text: String): Int {
        val widths = text.mapNotNull { glyph(it)?.first()?.length }
        return if (widths.isEmpty()) 0 else widths.sum() + GLYPH_GAP * (widths.size - 1)
    }

    fun patternOf(text: String): List<List<Boolean>> {
        val drawn = text.mapNotNull(::glyph)
        if (drawn.isEmpty()) return List(ROWS) { emptyList() }
        return List(ROWS) { row ->
            buildList {
                drawn.forEachIndexed { index, glyph ->
                    if (index > 0) repeat(GLYPH_GAP) { add(false) }
                    glyph[row].forEach { add(it == '#') }
                }
            }
        }
    }
}
