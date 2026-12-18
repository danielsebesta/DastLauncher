package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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

    private fun boolean(text: String, locale: Locale = en): Boolean? =
        (Calculator(locale).evaluate(text) as? CalculatorResult.BooleanValue)?.value

    private fun checkBooleans(locale: Locale, vararg cases: Pair<String, Boolean>) =
        cases.forEach { (text, expected) -> assertEquals("'$text' in $locale", expected, boolean(text, locale)) }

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

    @Test
    fun `max and min take one or more arguments`() = check(
        en,
        "max(1,9,3)" to "9", "min(1,9,3)" to "1", "max(5)" to "5", "min(5)" to "5",
        "max(-1,-5)" to "-1", "min(-1,-5)" to "-5", "max(1+2,2*2)" to "4",
        "max(min(5,2),3)" to "3", "max(1,max(2,3))" to "3", "min(max(1,9),4)" to "4",
        "max(2,3)*min(4,5)" to "12", "sqrt(max(16,9))" to "4",
    )

    @Test
    fun `round floor ceil and abs`() = check(
        en,
        "abs(-2.5)" to "2.5", "abs(2.5)" to "2.5",
        "floor(2.9)" to "2", "floor(-2.1)" to "-3", "floor(2)" to "2",
        "ceil(2.1)" to "3", "ceil(-2.9)" to "-2", "ceil(2)" to "2", "ceiling(2.1)" to "3",
        "round(2.5)" to "3", "round(2.4)" to "2", "round(-2.5)" to "-3", "round(-2.4)" to "-2",
        "round(3.14159,2)" to "3.14", "round(1.25,1)" to "1.3", "round(1234,-2)" to "1200",
        "round(1250,-2)" to "1300", "round(1+2,1)" to "3", "floor(max(1.9,2.1))" to "2",
    )

    @Test
    fun `comparisons yield booleans`() {
        checkBooleans(
            en,
            "1<2" to true, "2<1" to false, "2<=2" to true, "2<=1" to false,
            "3>2" to true, "2>3" to false, "3>=3" to true, "2>=3" to false,
            "2==2" to true, "2==3" to false, "2!=3" to true, "2!=2" to false,
            "1+1==2" to true, "2*3>5" to true, "10/4==2.5" to true, "2^3==8" to true,
            "-1<0" to true, "1<2 == true" to true, "(1<2)==(3<4)" to true, "(1<2)!=(3<4)" to false,
        )
        assertTrue(Calculator(en).evaluate("2<3") is CalculatorResult.BooleanValue)
        assertEquals("2<3", Calculator(en).evaluate("2<3")?.expression)
    }

    @Test
    fun `boolean operators and literals`() {
        checkBooleans(
            en,
            "true and true" to true, "true and false" to false,
            "false or true" to true, "false or false" to false,
            "1<2 and 2<3" to true, "1<2 and 2<1" to false, "1<2 or 2<1" to true,
            "1<2 && 3<4" to true, "1>2 || 3>4" to false,
            "not (1<2)" to false, "not (1>2)" to true, "not true" to false, "not false" to true,
            "!(1<2)" to false, "!false" to true, "!!(1<2)" to true, "!(3==4)" to true,
            "(true)" to true,
        )
    }

    @Test
    fun `boolean precedence is or then and then not then comparison`() {
        checkBooleans(
            en,
            "true or false and false" to true,
            "false and true or true" to true,
            "not true and false" to false,
            "not 1<2" to false,
            "not 1>2" to true,
            "!1<2" to false,
            "1+1==2 and 2<3 or false" to true,
            "max(1,2)<3 and min(1,2)<2" to true,
        )
    }

    @Test
    fun `factorial and not and inequality are told apart by position`() {
        checkBooleans(en, "3! == 6" to true, "3! != 6" to false, "!(3==3)" to false)
        check(en, "3!+0" to "6")
    }

    @Test
    fun `and and or do not evaluate an operand they do not need`() {
        assertEquals(false, boolean("false and (1/0>0)"))
        assertEquals(true, boolean("true or (1/0>0)"))
        assertEquals(CalculationError.DivisionByZero, failure("true and (1/0>0)"))
        assertEquals(CalculationError.DivisionByZero, failure("false or (1/0>0)"))
    }

    @Test
    fun `wrong argument counts and kinds are invalid arguments`() {
        listOf(
            "max()", "min()", "round()", "round(1,2,3)", "floor()", "ceil()", "floor(1,2)",
            "sqrt()", "sqrt(1,2)", "abs()", "abs(1,2)", "round(1.5,0.5)", "round(1,16)", "round(1,-16)",
            "(1<2)+1", "1<2+true", "max(1<2,3)", "abs(1<2)", "not 1", "1 and 2", "true and 1",
            "1<(2<3)", "(1<2)==1", "1<2<3", "-true+1<2", "min(true,false)",
        ).forEach { assertEquals("'$it'", CalculationError.InvalidArguments, failure(it)) }
    }

    @Test
    fun `an incomplete comparison or call shows nothing`() {
        listOf(
            "max(", "max(1,", "max(1,,2)", "max(,1)", "max(1,2", "round(1,2,3", "1<", "<2", "1 and",
            "and true", "not", "!(1<2", "1 <> 2", "1 & 2", "1 | 2", "1 = 2", "true true", "note", "orange",
        ).forEach { assertNull("'$it'", Calculator(en).evaluate(it)) }
    }

    @Test
    fun `a bare boolean is not a calculation`() {
        listOf("true", "false").forEach { assertNull("'$it'", Calculator(en).evaluate(it)) }
        assertEquals(true, boolean("(true)"))
        assertEquals(false, boolean("true and false"))
    }

    @Test
    fun `in a comma decimal locale the semicolon separates arguments`() {
        check(
            cs,
            "max(1,5;2,25)" to "2,25", "min(1,5;2,25)" to "1,5", "round(2,5)" to "3",
            "round(2,5;0)" to "3", "round(1,25;1)" to "1,3", "floor(2,9)" to "2",
            "ceil(2,1)" to "3", "max(1,5;min(2,25;3))" to "2,25",
            "round(max(1,5;2,25)*2;1)" to "4,5",
        )
        checkBooleans(cs, "1,5<2,5" to true, "max(1,5;2)<3" to true, "max(1,5;2)<2" to false)
        // A comma stays the decimal separator in Czech, so this number has two of them and is invalid.
        assertNull(Calculator(cs).evaluate("max(1,5,2)"))
    }

    @Test
    fun `in a comma separator locale a grouping comma still groups inside a call`() {
        check(en, "max(1,000,2)" to "1000", "min(1,000,2)" to "2", "max(1.5,2)" to "2", "round(1.234,2)" to "1.23")
        // In this locale the comma separates, so 1, 5 and 2 are three arguments.
        check(en, "max(1,5,2)" to "5")
        // And the semicolon is not a separator here.
        assertNull(Calculator(en).evaluate("max(1;2)"))
        check(Locale.GERMANY, "max(1,5;2)" to "2")
    }

    @Test
    fun `a unit separation is still the converter's, not a comparison`() {
        // The calculator cannot read "km", so the text falls through to the unit converter (rule 51).
        assertNull(Calculator(en).evaluate("5 km > mi"))
        assertNull(Calculator(en).evaluate("5 km = mi"))
        assertEquals(true, boolean("5>3"))
    }

    @Test
    fun `the shown expression keeps argument separators between the numbers as evaluated`() {
        assertEquals("max(1000,2)", Calculator(en).evaluate("max(1,000,2)")?.expression)
        assertEquals("max(1,5,2)", Calculator(en).evaluate("max(1,5,2)")?.expression)
        assertEquals("max(1,5;2,25)", Calculator(cs).evaluate("max(1,5;2,25)")?.expression)
        assertEquals("round(1,5;1)", Calculator(cs).evaluate("round(1.5;1)")?.expression)
    }

    @Test
    fun `a long pasted text is not a calculation and does not crash`() {
        assertNull(Calculator(en).evaluate("(".repeat(10_000) + "1" + ")".repeat(10_000)))
        assertNull(Calculator(en).evaluate("1" + "+1".repeat(5_000)))
        assertNull(Calculator(en).evaluate("(".repeat(100) + "1+1" + ")".repeat(100)))
    }

    @Test
    fun `extremely small values keep their roots and logarithms`() {
        assertEquals("1e-200", value("sqrt(10^-400)"))
        assertEquals("-921.034037198", value("ln(10^-400)"))
        assertEquals("-400", value("log(10^-400)"))
    }

    /** The magnitude guard refuses anything past 309 digits before it can become infinite, both ways round. */
    @Test
    fun `the huge side of the same range stays refused, not infinite`() {
        assertEquals(CalculationError.TooLarge, failure("10^400"))
        assertEquals(CalculationError.TooLarge, failure("log(10^400)"))
    }
}
