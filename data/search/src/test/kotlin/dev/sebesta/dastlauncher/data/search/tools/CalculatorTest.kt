package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CalculatorTest {
    private val cs = Locale.forLanguageTag("cs-CZ")
    private val en = Locale.US

    private fun value(text: String, locale: Locale = en, angle: AngleUnit = AngleUnit.Degrees): String? =
        (Calculator(locale, angle).evaluate(text) as? CalculatorResult.Value)?.text

    private fun failure(text: String, locale: Locale = en) =
        (Calculator(locale).evaluate(text) as? CalculatorResult.Failure)?.error

    private fun check(locale: Locale, vararg cases: Pair<String, String>) =
        cases.forEach { (text, expected) -> assertEquals("'$text' in $locale", expected, value(text, locale)) }

    @Test
    fun `the examples of the spec table`() {
        assertEquals("3,75", value("1,5 + 2,25", cs))
        assertEquals("1001", value("1,000 + 1", en))
        assertEquals("2", value("1,000 + 1", cs))
        assertEquals("6,28", value("3.14 * 2", cs))
        assertEquals("230", value("200 + 15%"))
        assertEquals("30", value("200 * 15%"))
        assertEquals("10.2831853072", value("sqrt(16) + 2pi", en))
        assertEquals(CalculationError.DivisionByZero, failure("5/0"))
    }

    @Test
    fun `operators and signs`() = check(
        en,
        "2+3" to "5", "7-2" to "5", "6*7" to "42", "9/4" to "2.25", "2^10" to "1024",
        "6×7" to "42", "9÷4" to "2.25", "7−2" to "5", "6·7" to "42", "-(2+3)" to "-5", "2*-3" to "-6",
    )

    @Test
    fun `precedence follows rule 46`() = check(
        en,
        "-2^2" to "-4", "2^3^2" to "512", "2+3*4" to "14", "(2+3)*4" to "20", "2*3^2" to "18", "-2*3" to "-6",
        "2^-1" to "0.5", "10-4-3" to "3", "100/10/5" to "2", "3!^2" to "36", "2^3!" to "64",
    )

    @Test
    fun `factorial is for whole numbers 0 to 170`() {
        check(en, "5!" to "120", "0!+0" to "1", "3!+0" to "6", "170!+0" to "7.25741561531e306")
        assertEquals(CalculationError.OutsideDomain, failure("171!+0"))
        assertEquals(CalculationError.OutsideDomain, failure("2.5!+0"))
        assertEquals(CalculationError.OutsideDomain, failure("(0-3)!+0"))
    }

    @Test
    fun `percent after plus or minus is of the left operand and elsewhere divides by 100`() = check(
        en,
        "200 + 15%" to "230",
        "200 - 15%" to "170",
        "200 * 15%" to "30",
        "15%+0" to "0.15",
        "50%*2" to "1",
        "200/50%" to "400",
    )

    @Test
    fun `functions`() = check(
        en,
        "sqrt(16)" to "4", "abs(-3)" to "3", "ln(1)+0" to "0", "log(1000)" to "3", "log(100)+0" to "2",
        "sin(30)" to "0.5", "cos(60)" to "0.5", "tan(45)" to "1", "asin(1)" to "90", "acos(0)" to "90",
        "atan(1)" to "45", "sin(180)" to "0", "cos(90)" to "0", "sqrt(2)*sqrt(2)" to "2",
    )

    @Test
    fun `square roots are exact for squares and precise otherwise`() = check(
        en,
        "sqrt(16)" to "4",
        "sqrt(0)+0" to "0",
        "sqrt(2.25)" to "1.5",
        "sqrt(2)" to "1.41421356237",
        "sqrt(10^300)" to "1e150",
        "sqrt(0.0001)" to "0.01",
    )

    @Test
    fun `angles can be radians`() {
        assertEquals("0", value("sin(0)+0", angle = AngleUnit.Radians))
        assertEquals("1", value("sin(pi/2)", angle = AngleUnit.Radians))
        assertEquals("1.57079632679", value("asin(1)", angle = AngleUnit.Radians))
        assertEquals("0.0174524064373", value("sin(1)", angle = AngleUnit.Degrees))
    }

    @Test
    fun `constants and implicit multiplication`() = check(
        en,
        "2pi" to "6.28318530718", "2(3+4)" to "14", "(1+1)(2+2)" to "8", "2sqrt(4)" to "4", "π*2" to "6.28318530718",
        "e^1" to "2.71828182846", "2e" to "5.43656365692", "pi(2)" to "6.28318530718", "3pi*2" to "18.8495559215",
    )

    @Test
    fun `a bare number, constant or leading minus is not a calculation`() {
        listOf("5", "-5", "pi", "e", "3.14", "1 000", "", "  ").forEach { assertNull("'$it'", value(it)) }
        assertNull(Calculator(en).evaluate("5"))
    }

    @Test
    fun `an incomplete or invalid expression shows nothing`() {
        listOf("2+", "(2+3", "2+3)", "*3", "2 3", "2++", "sqrt", "sqrt 4", "foo(2)", "2x3", "()", "1..2+1", "2+(")
            .forEach { assertNull("'$it'", Calculator(en).evaluate(it)) }
    }

    @Test
    fun `exact decimal arithmetic for plus minus and times`() = check(
        en,
        "0.1+0.2" to "0.3",
        "0.3-0.1" to "0.2",
        "1.1*1.1" to "1.21",
        "0.1*3" to "0.3",
        "1/3" to "0.333333333333",
    )

    @Test
    fun `results have at most 12 significant digits and no grouping`() = check(
        en,
        "10/3" to "3.33333333333",
        "1000000*1000" to "1000000000",
        "2/3" to "0.666666666667",
        "123456789*1000" to "123456789000",
        "1/7" to "0.142857142857",
    )

    @Test
    fun `scientific notation below 1e-9 and from 1e15`() = check(
        en,
        "10^14*9" to "900000000000000",
        "10^15" to "1e15",
        "10^20/3" to "3.33333333333e19",
        "1/10^9" to "0.000000001",
        "1/10^10" to "1e-10",
        "-(10^15)" to "-1e15",
        "1/(3*10^12)" to "3.33333333333e-13",
    )

    @Test
    fun `the decimal separator of the result is the locale's`() {
        assertEquals("2,5", value("5/2", cs))
        assertEquals("2.5", value("5/2", en))
        assertEquals("1,5e15", value("1,5*10^15", cs))
    }

    @Test
    fun `number separators follow rule 48`() {
        check(en, "1,000 + 1" to "1001", "1,000,000 + 1" to "1000001", "1,5 + 1" to "2.5", "1.5 + 1" to "2.5")
        check(cs, "1,000 + 1" to "2", "1.000 + 1" to "2", "1,5 + 1" to "2,5", "1.5 + 1" to "2,5")
        check(Locale.GERMANY, "1.000 + 1" to "1001", "1,5 + 1" to "2,5", "1.000,5 + 1" to "1001,5")
        check(en, "1 000 + 1" to "1001", "1 000 000 + 1" to "1000001", "12 345 + 1" to "12346")
        check(cs, "1 000 + 1" to "1001", "1 000,5 + 1" to "1001,5")
        assertNull(Calculator(en).evaluate("1.5.5 + 1"))
        assertNull(Calculator(cs).evaluate("1,5,5 + 1"))
        assertNull(Calculator(en).evaluate("1,5.5 + 1"))
        assertNull(Calculator(cs).evaluate("1,5.5 + 1"))
    }

    @Test
    fun `a leading separator and a trailing one are decimal`() {
        check(en, ".5+1" to "1.5", "5.+1" to "6")
        check(cs, ",5+1" to "1,5")
    }

    @Test
    fun `complete expressions that cannot be evaluated have a message`() {
        assertEquals(CalculationError.DivisionByZero, failure("5/0"))
        assertEquals(CalculationError.DivisionByZero, failure("1/(2-2)"))
        assertEquals(CalculationError.OutsideDomain, failure("sqrt(-1)"))
        assertEquals(CalculationError.OutsideDomain, failure("ln(0)"))
        assertEquals(CalculationError.OutsideDomain, failure("log(-5)"))
        assertEquals(CalculationError.OutsideDomain, failure("asin(2)"))
        assertEquals(CalculationError.OutsideDomain, failure("tan(90)"))
        assertEquals(CalculationError.OutsideDomain, failure("(-8)^0.5"))
        assertEquals(CalculationError.TooLarge, failure("10^400"))
        assertEquals(CalculationError.TooLarge, failure("170!*170!"))
        assertEquals(CalculationError.DivisionByZero, failure("0^-1"))
    }

    @Test
    fun `huge exponents do not hang or overflow`() {
        assertEquals(CalculationError.TooLarge, failure("10^1000000"))
        assertTrue(Calculator(en).evaluate("2^0.5") is CalculatorResult.Value)
    }

    @Test
    fun `the expression is kept for display`() {
        assertEquals("2 + 3", Calculator(en).evaluate("  2 + 3 ")?.expression)
    }

    @Test
    fun `the shown expression uses each number as evaluated, in the locale's form`() {
        assertEquals("3,14 * 2", Calculator(cs).evaluate("3.14 * 2")?.expression)
        assertEquals("1,5 + 1", Calculator(cs).evaluate("1.5 + 1")?.expression)
        assertEquals("1.5 + 1", Calculator(en).evaluate("1,5 + 1")?.expression)
        assertEquals("1000 + 1", Calculator(en).evaluate("1,000 + 1")?.expression)
        assertEquals("1 + 1", Calculator(cs).evaluate("1.000 + 1")?.expression)
        assertEquals("1000 + 1", Calculator(en).evaluate("1 000 + 1")?.expression)
        assertEquals("0,5 + 1", Calculator(cs).evaluate(",5 + 1")?.expression)
        assertEquals("123456789012345 + 1", Calculator(en).evaluate("123456789012345 + 1")?.expression)
        assertEquals("1,5/0", Calculator(cs).evaluate("1.5/0")?.expression)
    }
}
