package dev.sebesta.dastlauncher.data.search.tools

sealed interface CalculatorResult {
    val expression: String

    data class Value(override val expression: String, val text: String) : CalculatorResult

    data class BooleanValue(override val expression: String, val value: Boolean) : CalculatorResult

    data class Bases(override val expression: String, val lines: List<BaseLine>) : CalculatorResult {
        val lead: BaseLine get() = lines.first()
    }

    data class Failure(override val expression: String, val error: CalculationError) : CalculatorResult
}
