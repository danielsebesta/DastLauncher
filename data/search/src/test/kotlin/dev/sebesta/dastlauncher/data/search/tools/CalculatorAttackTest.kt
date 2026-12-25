package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class CalculatorAttackTest {
    private sealed interface Expect {
        data object Nothing : Expect

        data class Answer(val text: String) : Expect

        data object AnyAnswer : Expect

        data class Lead(val radix: Int, val digits: String) : Expect

        data class Refused(val error: CalculationError) : Expect

        data class Truth(val value: Boolean) : Expect
    }

    private val en = Calculator(Locale.US)
    private val cs = Calculator(Locale.forLanguageTag("cs-CZ"))

    private fun actual(result: CalculatorResult?, expected: Expect): Expect = when (result) {
        null -> Expect.Nothing
        is CalculatorResult.Value -> if (expected == Expect.AnyAnswer) expected else Expect.Answer(result.text)
        is CalculatorResult.Bases -> Expect.Lead(result.lead.radix, result.lead.digits)
        is CalculatorResult.Failure -> Expect.Refused(result.error)
        is CalculatorResult.BooleanValue -> Expect.Truth(result.value)
    }

    private fun check(calculator: Calculator, cases: List<Pair<String, Expect>>) {
        val wrong = cases.mapNotNull { (text, expected) ->
            val got = actual(calculator.evaluate(text), expected)
            "'$text': expected $expected, got $got".takeIf { got != expected }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun `app names and ordinary words are not calculations`() = check(
        en,
        listOf(
            "2048", "3D", "3d", "e", "E", "z", "Z", "Max", "max", "Pi", "PI", "π", "Bin", "Dec", "Hex", "Oct", "Pie",
            "ee", "epi", "pipi", "ππ", "Tan", "Sin", "Log", "Abs", "Round", "Floor", "not", "and", "or", "xor", "mod",
            "of", "true", "false", "Base", "base 2", "Hex to bin", "Max to Pi", "7-Zip", "1Password", "9GAG",
            "4K Video", "360 Security", "Pi Network", "e-mail", "E-shop", "X", "x2", "2x", "Z1", "100 Days", "15 min",
            "5 min to h", "1 in to cm", "10 B to bit", "8 bit to hex", "1 dec", "2 bin", "Sin City", "Max Payne 3",
            "Test base 2", "Pie Launcher", "e e", "pi e", "Not now", "true love",
        ).map { it to Expect.Nothing },
    )

    @Test
    fun `unfinished text shows nothing`() = check(
        en,
        listOf(
            "2+", "2*(3+", "sqrt(", "sqrt(2", "max(1,", "1 <", "1 <<", "5 x", "5 xo", "5 mo", "~", "(", "((((", "-",
            "2^", "2**", "1 <=", "not", "0x", "0b", "0o", "0xG", "0b2", "0b102", "255 to", "255 to h", "255 base",
            "50% of", "20% z", "1 &&", "5 xor", "5 mod", "2 ==", "1 !=", "rad(", "~(", "-(",
        ).map { it to Expect.Nothing },
    )

    @Test
    fun `arithmetic edges`() = check(
        en,
        listOf(
            "pi*2" to Expect.Answer("6.28318530718"),
            "2pi" to Expect.Answer("6.28318530718"),
            "2 ** 3 ** 2" to Expect.Answer("512"),
            "2^-1" to Expect.Answer("0.5"),
            "-2^2" to Expect.Answer("-4"),
            "(-2)^2" to Expect.Answer("4"),
            "2^0.5" to Expect.Answer("1.41421356237"),
            "cbrt(-8)" to Expect.Answer("-2"),
            "10 mod 3" to Expect.Answer("1"),
            "-7 % 3" to Expect.Answer("-1"),
            "7 % -3" to Expect.Answer("-2.93"),
            "7 % (-3)" to Expect.Answer("1"),
            "3!!" to Expect.Answer("720"),
            "170!" to Expect.AnyAnswer,
            "((((((((1+1))))))))" to Expect.Answer("2"),
            "sin(30)" to Expect.Answer("0.5"),
            "sin(rad(pi/6))" to Expect.Answer("0.5"),
            "150 + 20%" to Expect.Answer("180"),
            "150 - 20%" to Expect.Answer("120"),
            "20% of 150" to Expect.Answer("30"),
            "20%" to Expect.Answer("0.2"),
            "1,000.5 + 1" to Expect.Answer("1001.5"),
            "1,5 + 1" to Expect.Answer("2.5"),
            "max(1,5,2)" to Expect.Answer("5"),
            "2*3" to Expect.Answer("6"),
            "9".repeat(300) + "+1" to Expect.AnyAnswer,
            "0xFFFFFFFFFFFFFFFF + 1" to Expect.AnyAnswer,
        ),
    )

    @Test
    fun `complete text that cannot be evaluated is refused, never thrown`() = check(
        en,
        listOf(
            "(-8)^(1/3)" to Expect.Refused(CalculationError.OutsideDomain),
            "10 % 0" to Expect.Refused(CalculationError.DivisionByZero),
            "5/0" to Expect.Refused(CalculationError.DivisionByZero),
            "0/0" to Expect.Refused(CalculationError.DivisionByZero),
            "0^-1" to Expect.Refused(CalculationError.DivisionByZero),
            "171!" to Expect.Refused(CalculationError.OutsideDomain),
            "(-1)!" to Expect.Refused(CalculationError.OutsideDomain),
            "2.5!" to Expect.Refused(CalculationError.OutsideDomain),
            "10^400" to Expect.Refused(CalculationError.TooLarge),
            "9^9^9" to Expect.Refused(CalculationError.TooLarge),
            "9".repeat(400) + "+1" to Expect.Refused(CalculationError.TooLarge),
            "sqrt(-1)" to Expect.Refused(CalculationError.OutsideDomain),
            "ln(0)" to Expect.Refused(CalculationError.OutsideDomain),
            "log(-1)" to Expect.Refused(CalculationError.OutsideDomain),
            "tan(90)" to Expect.Refused(CalculationError.OutsideDomain),
            "asin(2)" to Expect.Refused(CalculationError.OutsideDomain),
            "max()" to Expect.Refused(CalculationError.InvalidArguments),
            "sqrt(1,2)" to Expect.Refused(CalculationError.InvalidArguments),
            "6 && 3" to Expect.Refused(CalculationError.InvalidArguments),
        ),
    )

    @Test
    fun `programmer edges`() = check(
        en,
        listOf(
            "0xFF" to Expect.Lead(10, "255"),
            "0xff to bin" to Expect.Lead(2, "11111111"),
            "0x7FFFFFFFFFFFFFFF + 1" to Expect.Lead(10, "9223372036854775808"),
            "0xFFFFFFFFFFFFFFFF" to Expect.Lead(10, "18446744073709551615"),
            "~0" to Expect.Lead(10, "-1"),
            "1 << 63" to Expect.Lead(10, "9223372036854775808"),
            "-1 >> 1" to Expect.Lead(10, "-1"),
            "5 xor 3" to Expect.Lead(10, "6"),
            "6 & 3" to Expect.Lead(10, "2"),
            "6 | 3" to Expect.Lead(10, "7"),
            "5 ^ 3" to Expect.Answer("125"),
            "255 to hex" to Expect.Lead(16, "FF"),
            "255 TO HEX" to Expect.Lead(16, "FF"),
            "-1 to hex" to Expect.Lead(16, "FFFFFFFFFFFFFFFF"),
            "255 base 36" to Expect.Lead(36, "73"),
            "1 in hex" to Expect.Lead(16, "1"),
            "true && false" to Expect.Truth(false),
            "1 << 64" to Expect.Refused(CalculationError.InvalidArguments),
            "1 << -1" to Expect.Refused(CalculationError.InvalidArguments),
            "1 >> 64" to Expect.Refused(CalculationError.InvalidArguments),
            "0.5 & 1" to Expect.Refused(CalculationError.InvalidArguments),
            "1.5 to hex" to Expect.Refused(CalculationError.InvalidArguments),
            "2^64 to hex" to Expect.Refused(CalculationError.TooLarge),
            "255 base 37" to Expect.Nothing,
        ),
    )

    @Test
    fun `czech text`() = check(
        cs,
        listOf(
            "1 000,5 + 1" to Expect.Answer("1001,5"),
            "1.000,5 + 1" to Expect.Nothing,
            "1,5 * 2" to Expect.Answer("3"),
            "2,5 + 2,5" to Expect.Answer("5"),
            "max(1,5;2)" to Expect.Answer("2"),
            "20 % ze 150" to Expect.Answer("30"),
            "20 % z 150 + 5" to Expect.Answer("35"),
            "255 v hex" to Expect.Lead(16, "FF"),
            "255 hexadecimálně" to Expect.Lead(16, "FF"),
            "42 do soustavy 2" to Expect.Lead(2, "101010"),
            "5 z 10" to Expect.Nothing,
            "max(1;" to Expect.Nothing,
            "20 % z" to Expect.Nothing,
            "Kalkulačka" to Expect.Nothing,
            "Mapy" to Expect.Nothing,
            "z" to Expect.Nothing,
            "ze" to Expect.Nothing,
            "e" to Expect.Nothing,
            "Pí" to Expect.Nothing,
        ),
    )

    @Test
    fun `mixed separators that cannot be one number are not calculations`() {
        assertEquals(null, en.evaluate("1.000,5 + 1"))
        assertEquals(null, en.evaluate("1,2,3 + 1"))
        assertEquals(null, cs.evaluate("1,5.5 + 1"))
    }

    @Test
    fun `nesting deeper than the parser allows shows nothing instead of overflowing`() {
        assertEquals(null, en.evaluate("(".repeat(100) + "1" + ")".repeat(100) + "+1"))
        assertEquals(null, en.evaluate("-".repeat(200) + "1+1"))
        assertEquals(null, en.evaluate("2^".repeat(100) + "2"))
    }
}
