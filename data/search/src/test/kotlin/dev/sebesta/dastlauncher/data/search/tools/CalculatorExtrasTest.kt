package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class CalculatorExtrasTest {
    private val cs = Calculator(Locale.forLanguageTag("cs-CZ"))
    private val en = Calculator(Locale.US)

    private fun check(calculator: Calculator, vararg cases: Pair<String, String>) = cases.forEach { (text, expected) ->
        assertEquals("'$text'", expected, (calculator.evaluate(text) as? CalculatorResult.Value)?.text)
    }

    private fun failure(text: String) = (en.evaluate(text) as? CalculatorResult.Failure)?.error

    @Test
    fun `two stars are a power like the caret`() = check(
        en,
        "2**10" to "1024",
        "2 ** 3 ** 2" to "512",
        "-2**2" to "-4",
        "2**-1" to "0.5",
        "1.5**2" to "2.25",
        "2*3" to "6",
    )

    @Test
    fun `a percent sign before an operand is the remainder`() = check(
        en,
        "10 % 3" to "1",
        "10%3" to "1",
        "10 mod 3" to "1",
        "-7 % 3" to "-1",
        "7.5 % 2" to "1.5",
        "10 % (1+2)" to "1",
        "20 % sqrt(9)" to "2",
        "2 + 10 % 4 * 3" to "8",
        "17 % 10 % 4" to "3",
    )

    @Test
    fun `a percent sign before anything else is a percentage`() {
        check(en, "150 + 20%" to "180", "200 - 15%" to "170", "50% * 4" to "2", "200% - 1" to "1", "(20%)" to "0.2")
        check(cs, "150 + 20 %" to "180", "99,90 - 10 %" to "89,91")
    }

    @Test
    fun `a percentage of a number, in English and Czech`() {
        check(en, "20% of 150" to "30", "20 % of 1,500" to "300", "20% of (100+50)" to "30", "20% of 150 + 5" to "35")
        check(en, "200 + 10% of 50" to "205")
        check(cs, "20% z 150" to "30", "20 % z 1 500" to "300", "2,5 % ze 300" to "7,5", "100 - 20 % z 50" to "90")
        listOf("20% of", "20% z", "2 of 3", "of 3", "z", "ze", "20 of%").forEach {
            assertNull("'$it'", en.evaluate(it))
        }
    }

    @Test
    fun `cube roots are exact for cubes and take negative numbers`() = check(
        en,
        "cbrt(27)" to "3",
        "cbrt(-8)" to "-2",
        "cbrt(0)" to "0",
        "cbrt(0.001)" to "0.1",
        "cbrt(2)" to "1.25992104989",
        "cbrt(10^300)" to "1e100",
        "cbrt(10^-400*10)" to "1e-133",
    )

    @Test
    fun `rad takes an angle in radians`() {
        check(en, "sin(rad(pi/2))" to "1", "cos(rad(pi))" to "-1", "sin(rad(pi))" to "0", "tan(rad(pi/4))" to "1")
        check(Calculator(Locale.US, AngleUnit.Radians), "sin(rad(pi/2))" to "1")
    }

    @Test
    fun `a remainder by zero has a message`() {
        assertEquals(CalculationError.DivisionByZero, failure("5 % 0"))
        assertEquals(CalculationError.DivisionByZero, failure("5 mod (2-2)"))
    }

    @Test
    fun `nothing shows while an expression is being typed`() {
        val whole = "sqrt(16) + 2 ** 3 % 5"
        val shown = whole.indices.map { whole.substring(0, it + 1) }.filter { en.evaluate(it) != null }
        assertEquals(
            listOf("sqrt(16)", "sqrt(16) ", "sqrt(16) + 2", "sqrt(16) + 2 ", "sqrt(16) + 2 ** 3").sorted(),
            shown.filterNot { it.contains("3 ") }.sorted(),
        )
    }
}
