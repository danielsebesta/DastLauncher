package dev.sebesta.dastlauncher.data.search.tools

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import java.math.BigDecimal
import java.math.MathContext
import java.util.Locale

class PercentPhrase(locale: Locale) {
    private val formatter = NumberFormatter(NumberLocale.of(locale))
    private val normalizer = TextNormalizer()

    fun evaluate(text: String): CalculatorResult? {
        val echo = text.trim()
        if (echo.isEmpty() || echo.length > MAX_LENGTH) return null
        val folded = normalizer.foldText(echo).replace(whitespace, " ")
        return ofBase(folded, echo) ?: share(folded, echo) ?: change(folded, echo)
    }

    private fun ofBase(folded: String, echo: String): CalculatorResult? {
        val match = OF_BASE.matchEntire(folded) ?: return null
        val percent = number(match.groupValues[1]) ?: return null
        val base = number(match.groupValues[2]) ?: return null
        return value(echo, base.multiply(percent).movePointLeft(2))
    }

    private fun share(folded: String, echo: String): CalculatorResult? {
        val match = SHARE.matchEntire(folded) ?: return null
        val part = number(match.groupValues[1]) ?: return null
        val base = number(match.groupValues[2]) ?: return null
        if (base.signum() == 0) return CalculatorResult.Failure(echo, CalculationError.DivisionByZero)
        val percent = part.multiply(BigDecimal(100)).divide(base, MathContext(15))
        return CalculatorResult.Value(echo, "${formatter.format(percent, SIGNIFICANT_DIGITS)} %")
    }

    private fun change(folded: String, echo: String): CalculatorResult? {
        val match = CHANGE.matchEntire(folded) ?: return null
        val value = number(match.groupValues[1]) ?: return null
        val base = number(match.groupValues[3]) ?: return null
        if (base.signum() == 0) return CalculatorResult.Failure(echo, CalculationError.DivisionByZero)
        val percent = value.subtract(base).multiply(BigDecimal(100)).divide(base, MathContext(15))
        val sign = if (percent.signum() > 0) "+" else ""
        return CalculatorResult.Value(echo, "$sign${formatter.format(percent, SIGNIFICANT_DIGITS)} %")
    }

    private fun value(echo: String, result: BigDecimal): CalculatorResult =
        CalculatorResult.Value(echo, formatter.format(result, SIGNIFICANT_DIGITS))

    private fun number(text: String): BigDecimal? = try {
        BigDecimal(text.replace(',', '.'))
    } catch (_: NumberFormatException) {
        null
    }

    private companion object {
        const val MAX_LENGTH = 120
        const val SIGNIFICANT_DIGITS = 12
        const val NUM = """(-?\d+(?:[.,]\d+)?)"""
        val whitespace = Regex("""\s+""")
        val OF_BASE = Regex(
            """^(?:kolik je |how much is |what is |spropitne |tip )?""" +
                """$NUM\s*(?:%|procent|percent)\s+(?:z|ze|of)\s+$NUM$""",
        )
        val SHARE = Regex(
            """^(?:kolik je |what is )?""" +
                """$NUM\s+(?:z|ze|of)\s+$NUM\s+(?:v procentech|in percent|as a percent(?:age)?)$""",
        )
        val CHANGE = Regex(
            """^(?:o kolik procent je |how many percent (?:more|less) is )""" +
                """$NUM\s+(vic|vetsi|mene|mensi|more|less)?\s*(?:nez|than)\s+$NUM$""",
        )
    }
}
