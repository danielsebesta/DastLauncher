package dev.sebesta.dastlauncher.data.search.tools

/** One line of a conversion: tapping copies [number], long-pressing copies [text]. */
data class ConversionLine(val number: String, val unit: String) {
    val text: String get() = "$number $unit"
}

/**
 * The answer to a text that is a quantity (rule 51). With a target unit there is one line, otherwise up to four.
 *
 * @property quantity the input echoed the way the calculator echoes its expression, as "5 km"; the row shows it
 *   above the lines. Like the results, it uses the locale's decimal separator.
 */
data class ConversionResult(val quantity: String, val lines: List<ConversionLine>)
