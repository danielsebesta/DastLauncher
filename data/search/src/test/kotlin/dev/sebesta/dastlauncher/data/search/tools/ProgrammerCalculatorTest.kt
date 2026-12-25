package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class ProgrammerCalculatorTest {
    private val cs = Calculator(Locale.forLanguageTag("cs-CZ"))
    private val en = Calculator(Locale.US)

    private fun bases(text: String, calculator: Calculator = en) = calculator.evaluate(text) as? CalculatorResult.Bases

    private fun decimal(text: String) = bases(text)?.lines?.first { it.radix == 10 }?.digits

    private fun failure(text: String) = (en.evaluate(text) as? CalculatorResult.Failure)?.error

    @Test
    fun `a prefixed number shows in every base`() {
        listOf("0xFF", "0xff", "0XFF", "0b11111111", "0B11111111", "0o377", "0O377").forEach {
            assertEquals("'$it'", listOf("255", "FF", "11111111", "377"), bases(it)?.lines?.map(BaseLine::digits))
        }
        assertEquals(listOf(10, 16, 2, 8), bases("0xFF")?.lines?.map(BaseLine::radix))
        assertEquals(listOf("255", "0xFF", "0b11111111", "0o377"), bases("0xFF")?.lines?.map(BaseLine::prefixed))
    }

    @Test
    fun `a whole number converts to the base asked for`() {
        val spellings = listOf("255 to hex", "255 in hex", "255 na hex", "255 do hex", "255 > hex", "255 to HEX")
        (spellings + listOf("255 as hexadecimal", "255 to base 16", "255 base 16", "255 šestnáctkově")).forEach {
            assertEquals("'$it'", BaseLine(16, "FF"), bases(it)?.lead)
        }
        assertEquals(BaseLine(2, "11111111"), bases("0xFF to bin")?.lead)
        assertEquals(BaseLine(10, "22"), bases("0b10110 to dec")?.lead)
        assertEquals(BaseLine(2, "101010"), bases("42 base 2")?.lead)
        assertEquals(BaseLine(2, "101010"), bases("42 do soustavy 2", cs)?.lead)
        assertEquals(BaseLine(2, "101010"), bases("42 binárně", cs)?.lead)
        assertEquals(BaseLine(8, "52"), bases("42 osmičkově", cs)?.lead)
        assertEquals(BaseLine(16, "3E8"), bases("1 000 na hex", cs)?.lead)
        assertEquals("255", bases("255 to hex")?.expression)
        assertEquals(listOf(16, 10, 2, 8), bases("255 to hex")?.lines?.map(BaseLine::radix))
    }

    @Test
    fun `an expression converts too`() {
        assertEquals("1E", bases("(5+10)*2 to hex")?.lead?.digits)
        assertEquals("0xF0 | 0x0F", bases("0xF0 | 0x0F to bin")?.expression)
        assertEquals("11111111", bases("0xF0 | 0x0F to bin")?.lead?.digits)
    }

    @Test
    fun `another base comes first above the four usual ones`() {
        val answer = bases("42 base 7")
        assertEquals(BaseLine(7, "60"), answer?.lead)
        assertEquals(listOf(7, 10, 16, 2, 8), answer?.lines?.map(BaseLine::radix))
        assertEquals("-60", bases("-42 base 7")?.lead?.digits)
        assertEquals("16", bases("42 base 36")?.lead?.digits)
        listOf("42 base 1", "42 base 37", "42 base", "42 base x").forEach { assertNull("'$it'", en.evaluate(it)) }
    }

    @Test
    fun `bitwise operators`() {
        val cases = mapOf(
            "12 & 10" to "8", "12 | 10" to "14", "12 xor 10" to "6", "~0" to "-1", "~5" to "-6", "~~5" to "5",
            "1 << 10" to "1024", "1024 >> 3" to "128", "-8 >> 1" to "-4", "0xFF & 0x0F" to "15",
            "0xF0 | 0b1111" to "255", "0xFF xor 0x0F" to "240", "0xFF+1" to "256", "~0xFF & 0xFFFF" to "65280",
        )
        cases.forEach { (text, expected) -> assertEquals("'$text'", expected, decimal(text)) }
    }

    @Test
    fun `bitwise precedence is shifts, and, xor, or, all below plus and above comparisons`() {
        assertEquals("8", decimal("1 << 2 + 1"))
        assertEquals("7", decimal("1 | 2 xor 6 & 4 | 1"))
        assertEquals("3", decimal("1 | 1 << 1"))
        assertEquals(true, (en.evaluate("6 & 3 == 2") as? CalculatorResult.BooleanValue)?.value)
        assertEquals(true, (en.evaluate("0xFF == 255 && 1 << 3 > 7") as? CalculatorResult.BooleanValue)?.value)
    }

    @Test
    fun `the caret is always a power and xor always a bitwise operation`() {
        assertEquals("225", decimal("0xF ^ 2"))
        assertEquals("1024", (en.evaluate("2^10") as? CalculatorResult.Value)?.text)
        assertEquals("8", decimal("2 xor 10"))
        assertEquals("8", decimal("2xor10"))
    }

    @Test
    fun `negative numbers show their 64 bits`() {
        val lines = bases("-2 to hex")?.lines.orEmpty().associate { it.radix to it.digits }
        assertEquals("-2", lines[10])
        assertEquals("FFFFFFFFFFFFFFFE", lines[16])
        assertEquals("1".repeat(63) + "0", lines[2])
        assertEquals("1777777777777777777776", lines[8])
    }

    @Test
    fun `the edges of 64 bits`() {
        assertEquals("18446744073709551615", decimal("0xFFFFFFFFFFFFFFFF"))
        assertEquals("0", decimal("~0xFFFFFFFFFFFFFFFF"))
        assertEquals("8000000000000000", bases("-9223372036854775808 to hex")?.lead?.digits)
        assertEquals("9223372036854775808", decimal("1 << 63"))
        assertEquals(CalculationError.TooLarge, failure("2 << 63"))
        assertEquals(CalculationError.TooLarge, failure("2^64 to hex"))
        assertEquals(CalculationError.TooLarge, failure("2^200 & 1"))
        assertEquals(CalculationError.InvalidArguments, failure("1 << 64"))
        assertEquals(CalculationError.InvalidArguments, failure("1 << -1"))
        assertEquals(CalculationError.TooLarge, failure("1 << 10^30"))
        assertTrue(en.evaluate("0x1FFFFFFFFFFFFFFFFF") is CalculatorResult.Value)
    }

    @Test
    fun `fractions have no bits and no base`() {
        assertEquals(CalculationError.InvalidArguments, failure("2.5 & 1"))
        assertEquals(CalculationError.InvalidArguments, failure("~0.5"))
        assertEquals(CalculationError.InvalidArguments, failure("2.5 to hex"))
        assertEquals("127.5", (en.evaluate("0xFF / 2") as? CalculatorResult.Value)?.text)
        assertEquals(CalculationError.DivisionByZero, failure("0xFF / 0"))
        assertEquals("FF", bases("255.0 to hex")?.lead?.digits)
    }

    @Test
    fun `unfinished and unrelated text shows nothing`() {
        listOf(
            "0x", "0b", "0o", "0b2", "0b102", "0xG", "0o8", "255 to", "255 to he", "to hex", "hex", "base 2", "255 hex",
            "25 dec", "5 &", "& 5", "5 <<", "~", "xor", "5 xor", "maps to hex", "bin", "1 <<< 2", "0xFF 2",
        ).forEach { assertNull("'$it'", en.evaluate(it)) }
    }

    @Test
    fun `the shown expression keeps prefixed numbers as typed`() {
        assertEquals("0b0010 + 0x00ff", bases(" 0b0010 + 0x00ff ")?.expression)
        assertEquals("1000 & 0xFF", bases("1,000 & 0xFF")?.expression)
    }
}
