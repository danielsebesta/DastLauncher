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
    private val numbers = NumberScanner(numberLocale)
    private val tokenizer = Tokenizer(numbers)
    private val formatter = NumberFormatter(numberLocale)

    /** Null for text that is not a complete expression: nothing is shown for it. */
    fun evaluate(text: String): CalculatorResult? {
        val trimmed = text.trim()
        val tokens = tokenizer.tokenize(trimmed)?.takeIf { it.isNotEmpty() } ?: return null
        val parsed = ExpressionParser(tokens).parse()?.takeIf { it.isCalculation } ?: return null
        // Echo the numbers as evaluated, in the locale's own form: a dot typed in a comma locale (or a grouping
        // comma in a dot locale) must not be shown next to a result written the other way.
        val expression = echoExpression(trimmed)
        return try {
            val value = ExpressionEvaluator(angleUnit).evaluate(parsed.tree)
            CalculatorResult.Value(expression, formatter.format(value, SIGNIFICANT_DIGITS))
        } catch (failure: CalculationException) {
            CalculatorResult.Failure(expression, failure.error)
        } catch (_: ArithmeticException) {
            CalculatorResult.Failure(expression, CalculationError.TooLarge)
        }
    }

    /** [text] with every number replaced by its scanned value in the locale's form; everything else is kept. */
    private fun echoExpression(text: String): String {
        val echoed = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val startsNumber = c.isDigit() || ((c == '.' || c == ',') && text.getOrNull(i + 1)?.isDigit() == true)
            val scanned = if (startsNumber) numbers.scan(text, i) else null
            if (scanned == null) {
                echoed.append(c)
                i++
            } else {
                echoed.append(formatter.formatExact(scanned.value))
                i = scanned.end
            }
        }
        return echoed.toString()
    }

    private companion object {
        const val SIGNIFICANT_DIGITS = 12
    }
}
