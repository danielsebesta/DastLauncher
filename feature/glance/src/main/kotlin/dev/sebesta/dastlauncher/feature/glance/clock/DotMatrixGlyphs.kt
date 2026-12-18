package dev.sebesta.dastlauncher.feature.glance.clock

/**
 * The dot-matrix alphabet: every glyph is a [ROWS] tall grid of lit and unlit dots written out here, so the style
 * needs no font and no asset. Digits are [DIGIT_COLUMNS] wide; the colon and the date separators are narrower, so
 * the time keeps the width a clock has rather than the width of a sign.
 *
 * A character with no glyph (a letter in a date, a marker) contributes no columns at all instead of a blank gap:
 * the face only ever asks for digits and separators, and anything else is the caller's text to keep.
 */
internal object DotMatrixGlyphs {
    const val ROWS = 7
    const val DIGIT_COLUMNS = 5

    /** One blank column between two glyphs, so neighbouring digits never merge into one blob. */
    const val GLYPH_GAP = 1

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

    /** The grid for [char], or null when the matrix has no glyph for it. */
    fun glyph(char: Char): List<String>? = glyphs[char]

    /** How many dot columns [text] takes, gaps between glyphs included. Zero when nothing in it can be drawn. */
    fun columnsOf(text: String): Int {
        val widths = text.mapNotNull { glyphs[it]?.first()?.length }
        return if (widths.isEmpty()) 0 else widths.sum() + GLYPH_GAP * (widths.size - 1)
    }

    /**
     * [text] as rows of lit dots, [ROWS] rows of [columnsOf] entries. The face draws from this and the tests read
     * it, so what is checked is what is drawn.
     */
    fun patternOf(text: String): List<List<Boolean>> {
        val drawn = text.mapNotNull { glyphs[it] }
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
