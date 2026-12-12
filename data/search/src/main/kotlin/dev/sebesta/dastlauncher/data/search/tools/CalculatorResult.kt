package dev.sebesta.dastlauncher.data.search.tools

/** The answer to a text that is a complete expression. An incomplete expression has no result at all. */
sealed interface CalculatorResult {
    val expression: String

    /** [text] uses the locale's decimal separator, no grouping, and is what tapping copies. */
    data class Value(override val expression: String, val text: String) : CalculatorResult

    /** A comparison or boolean result. The screen shows the localised word for [value] and copies that word. */
    data class BooleanValue(override val expression: String, val value: Boolean) : CalculatorResult

    data class Failure(override val expression: String, val error: CalculationError) : CalculatorResult
}
