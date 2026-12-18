package dev.sebesta.dastlauncher.data.search.tools

import java.util.Locale

/**
 * The calculator of rules 45 to 50, with our own parser. The text is a calculation only when all of it parses and it
 * contains an operator, a function or a bracket; a bare number, constant, boolean or leading minus is not one.
 */
class Calculator(
    locale: Locale,
    private val angleUnit: AngleUnit = AngleUnit.Degrees,
) {
    private val numberLocale = NumberLocale.of(locale)
    private val numbers = NumberScanner(numberLocale)
    private val tokenizer = Tokenizer(numbers, numberLocale)
    private val names = NameScanner()
    private val formatter = NumberFormatter(numberLocale)

    /** Null for text that is not a complete expression: nothing is shown for it. */
    fun evaluate(text: String): CalculatorResult? {
        // A pasted wall of text is not a calculation; bounding the length also bounds parser/evaluator recursion.
        if (text.length > MAX_LENGTH) return null
        val trimmed = text.trim()
        val tokens = tokenizer.tokenize(trimmed)?.takeIf { it.isNotEmpty() } ?: return null
        val parsed = ExpressionParser(tokens).parse()?.takeIf { it.isCalculation } ?: return null
        // Echo the numbers as evaluated, in the locale's own form: a dot typed in a comma locale (or a grouping
        // comma in a dot locale) must not be shown next to a result written the other way.
        val expression = echoExpression(trimmed)
        return try {
            when (val value = ExpressionEvaluator(angleUnit).evaluate(parsed.tree)) {
                is ExpressionEvaluator.Value.Number ->
                    CalculatorResult.Value(expression, formatter.format(value.value, SIGNIFICANT_DIGITS))

                is ExpressionEvaluator.Value.Bool -> CalculatorResult.BooleanValue(expression, value.value)
            }
        } catch (failure: CalculationException) {
            CalculatorResult.Failure(expression, failure.error)
        } catch (_: ArithmeticException) {
            CalculatorResult.Failure(expression, CalculationError.TooLarge)
        }
    }

    /**
     * [text] with every number replaced by its scanned value in the locale's form; everything else is kept. A comma
     * that separates function arguments (rule 48) is kept as between two numbers, not read into either of them.
     */
    private fun echoExpression(text: String): String {
        val echoed = StringBuilder(text.length)
        val functionBrackets = ArrayList<Boolean>()
        var functionPending = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val separatedCall = numberLocale.decimal != ',' && functionBrackets.lastOrNull() == true
            when {
                c == ',' && separatedCall -> {
                    echoed.append(c)
                    functionPending = false
                    i++
                }

                c.isLetter() -> {
                    val end = letterRunEnd(text, i)
                    echoed.append(text, i, end)
                    functionPending = endsWithFunction(text.substring(i, end).lowercase())
                    i = end
                }

                else -> {
                    val step = echoOther(text, i, echoed, functionBrackets, functionPending, separatedCall)
                    functionPending = step.second
                    i = step.first
                }
            }
        }
        return echoed.toString()
    }

    /** Echoes the number or symbol at [at]; returns the next index and whether a function name is pending. */
    private fun echoOther(
        text: String,
        at: Int,
        echoed: StringBuilder,
        functionBrackets: MutableList<Boolean>,
        functionPending: Boolean,
        separatedCall: Boolean,
    ): Pair<Int, Boolean> {
        val c = text[at]
        val startsNumber = c.isDigit() || ((c == '.' || c == ',') && text.getOrNull(at + 1)?.isDigit() == true)
        val scanned = if (startsNumber) numbers.scan(text, at, separatedCall) else null
        if (scanned != null) {
            echoed.append(formatter.formatExact(scanned.value))
            return scanned.end to false
        }
        echoed.append(c)
        return (at + 1) to echoBracket(c, functionBrackets, functionPending)
    }

    private fun echoBracket(c: Char, functionBrackets: MutableList<Boolean>, functionPending: Boolean): Boolean {
        when (c) {
            '(' -> functionBrackets += functionPending
            ')' -> if (functionBrackets.isNotEmpty()) functionBrackets.removeAt(functionBrackets.lastIndex)
        }
        return false
    }

    private fun endsWithFunction(word: String): Boolean {
        val scanned = ArrayList<Token>()
        return names.scan(word, scanned) && scanned.lastOrNull() is Token.Function
    }

    private companion object {
        const val SIGNIFICANT_DIGITS = 12
        const val MAX_LENGTH = 512
    }
}
