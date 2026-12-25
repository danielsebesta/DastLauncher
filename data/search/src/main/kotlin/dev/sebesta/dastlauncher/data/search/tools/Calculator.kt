package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.util.Locale

class Calculator(
    locale: Locale,
    angleUnit: AngleUnit = AngleUnit.Degrees,
) {
    private val numberLocale = NumberLocale.of(locale)
    private val numbers = NumberScanner(numberLocale)
    private val tokenizer = Tokenizer(numbers, numberLocale)
    private val formatter = NumberFormatter(numberLocale)
    private val echo = ExpressionEcho(numbers, numberLocale, formatter)
    private val baseTargets = BaseTarget.Finder()
    private val evaluator = ExpressionEvaluator(angleUnit)

    fun evaluate(text: String): CalculatorResult? {
        if (text.length > MAX_LENGTH) return null
        val trimmed = text.trim()
        val target = baseTargets.find(trimmed)
        val shown = target?.expression ?: trimmed
        val parsed = parse(shown)?.takeIf { it.isCalculation || target != null } ?: return null
        val expression = echo.of(shown)
        return try {
            when (val value = evaluator.evaluate(parsed.tree)) {
                is ExpressionEvaluator.Value.Number -> when {
                    target != null -> inAskedBase(expression, value.value, target.radix)
                    parsed.isProgrammer -> inEveryBase(expression, value.value) ?: plain(expression, value.value)
                    else -> plain(expression, value.value)
                }

                is ExpressionEvaluator.Value.Bool -> CalculatorResult.BooleanValue(expression, value.value)
            }
        } catch (failure: CalculationException) {
            CalculatorResult.Failure(expression, failure.error)
        } catch (_: ArithmeticException) {
            CalculatorResult.Failure(expression, CalculationError.TooLarge)
        }
    }

    private fun parse(text: String): ExpressionParser.Parsed? {
        val tokens = tokenizer.tokenize(text)?.takeIf { it.isNotEmpty() } ?: return null
        return ExpressionParser(tokens).parse()
    }

    private fun plain(expression: String, value: BigDecimal) =
        CalculatorResult.Value(expression, formatter.format(value, SIGNIFICANT_DIGITS))

    private fun inEveryBase(expression: String, value: BigDecimal): CalculatorResult? {
        val word = IntegerInBases.wordOf(value) ?: return null
        return CalculatorResult.Bases(expression, IntegerInBases.lines(word, lead = NumberBase.Decimal.radix))
    }

    private fun inAskedBase(expression: String, value: BigDecimal, radix: Int): CalculatorResult {
        if (!IntegerInBases.isWhole(value)) {
            return CalculatorResult.Failure(expression, CalculationError.InvalidArguments)
        }
        val word = IntegerInBases.wordOf(value)
            ?: return CalculatorResult.Failure(expression, CalculationError.TooLarge)
        return CalculatorResult.Bases(expression, IntegerInBases.lines(word, lead = radix))
    }

    private companion object {
        const val SIGNIFICANT_DIGITS = 12
        const val MAX_LENGTH = 512
    }
}
