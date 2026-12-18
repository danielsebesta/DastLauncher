package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class PercentPhraseTest {
    private val cs = PercentPhrase(Locale.forLanguageTag("cs-CZ"))
    private val en = PercentPhrase(Locale.US)

    private fun value(phrase: PercentPhrase, text: String): String? =
        (phrase.evaluate(text) as? CalculatorResult.Value)?.text

    @Test
    fun `a percent of a base, Czech and English`() {
        assertEquals("30", value(cs, "15 % z 200"))
        assertEquals("30", value(cs, "kolik je 15 procent z 200"))
        assertEquals("30", value(en, "15 percent of 200"))
        assertEquals("120", value(cs, "spropitné 15 % z 800"))
        assertEquals("7,5", value(cs, "2,5 % z 300"))
    }

    @Test
    fun `a share of a base answers with the percent sign`() {
        assertEquals("15 %", value(cs, "30 z 200 v procentech"))
        assertEquals("15 %", value(en, "30 of 200 as a percent"))
        val failure = cs.evaluate("30 z 0 v procentech") as? CalculatorResult.Failure
        assertEquals(CalculationError.DivisionByZero, failure?.error)
    }

    @Test
    fun `a change against a base is signed`() {
        assertEquals("+15 %", value(cs, "o kolik procent je 230 víc než 200"))
        assertEquals("-15 %", value(cs, "o kolik procent je 170 méně než 200"))
        assertEquals("+15 %", value(en, "how many percent more is 230 than 200"))
    }

    @Test
    fun `expressions and ordinary text are not percent phrases`() {
        assertNull(cs.evaluate("200 + 15%"))
        assertNull(cs.evaluate("15 %"))
        assertNull(cs.evaluate("banka"))
        assertNull(cs.evaluate("15 % z banka"))
    }
}
