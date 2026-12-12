package dev.sebesta.dastlauncher.data.search.tools

import java.util.Locale

/**
 * The calculator of rules 45 to 50, with our own parser. The text is a calculation only when all of it parses and it
 * contains an operator, a function or a bracket; a bare number, constant or leading minus is not one.
 */
class Calculator(
    locale: Locale,
    private val angleUnit: AngleUnit = AngleUnit.Degrees,
) {
    private val numberLocale = NumberLocale.of(locale)
    private val tokenizer = Tokenizer(NumberScanner(numberLocale))
    private val formatter = NumberFormatter(numberLocale)

    /** Null for text that is not a complete expression: nothing is shown for it. */
    fun evaluate(text: String): CalculatorResult? {
        val expression = text.trim()
        val tokens = tokenizer.tokenize(expression)?.takeIf { it.isNotEmpty() } ?: return null
        val parsed = ExpressionParser(tokens).parse()?.takeIf { it.isCalculation } ?: return null
        return try {
            val value = ExpressionEvaluator(angleUnit).evaluate(parsed.tree)
            CalculatorResult.Value(expression, formatter.format(value, SIGNIFICANT_DIGITS))
        } catch (failure: CalculationException) {
            CalculatorResult.Failure(expression, failure.error)
        } catch (_: ArithmeticException) {
            CalculatorResult.Failure(expression, CalculationError.TooLarge)
        }
    }

    private companion object {
        const val SIGNIFICANT_DIGITS = 12
    }
}
