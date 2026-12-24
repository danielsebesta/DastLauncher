package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale
import kotlin.random.Random
import kotlin.system.measureNanoTime

class CalculatorFuzzTest {
    private val pieces = listOf(
        "1", "42", "0", "7", "3,5", "1.5", "1 000", "0x1F", "0b101", "0o17", "0x", "9999999999", "+", "-", "*", "/",
        "^", "**", "%", " mod ", " xor ", "&", "|", "<<", ">>", "~", "!", "(", ")", "sqrt(", "cbrt(", "rad(", "max(",
        "round(", "sin(", "ln(", "pi", "e", "π", " of ", " z ", " to hex", " base 2", " na bin", ",", ";", "<", "==",
        "!=", " and ", " or ", "not ", "true", " ", "km", " min", "Max", "Bin", "Dec", "2048", "3D",
    )
    private val unfinished = listOf(
        "+", "-", "*", "/", "^", "**", "mod", "xor", "&", "|", "<<", ">>", "~", "(", "sqrt(", "cbrt(", "rad(", "max(",
        "round(", "sin(", "ln(", "of", "z", "<", "==", "!=", "and", "or", "not",
    )

    private fun typed(random: Random): String =
        List(random.nextInt(1, MAX_PIECES)) { pieces.random(random) }.joinToString("")

    private fun isUnfinished(text: String): Boolean {
        val trimmed = text.trimEnd()
        val last = unfinished.firstOrNull { trimmed.endsWith(it) } ?: return false
        val before = trimmed.getOrNull(trimmed.length - last.length - 1)
        return !last.first().isLetter() || before == null || !before.isLetter()
    }

    @Test
    fun `random typing never throws, never stalls and leaves unfinished text without an answer`() {
        val random = Random(SEED)
        listOf(Locale.US, Locale.forLanguageTag("cs-CZ")).forEach { locale ->
            val tools = NumberTools(locale)
            repeat(TEXTS) {
                val text = typed(random)
                var answer: CalculatorResult? = null
                val nanos = measureNanoTime {
                    answer = tools.calculator.evaluate(text)
                    tools.converter.convert(text)
                    tools.percentPhrase.evaluate(text)
                }
                assertTrue("'$text' took ${nanos / NANOS_PER_MILLI} ms", nanos < LIMIT_NANOS)
                if (isUnfinished(text)) assertNull("'$text' is unfinished", answer)
            }
        }
    }

    @Test
    fun `every prefix of a long expression is safe and an unfinished one shows nothing`() {
        val texts = listOf(
            "sqrt(16) + 2*(3+4)^2 - 20% of 150",
            "max(1,5;2,25) * round(2,5;0) - 20 % z 150",
            "(0xF0 | 0x0F) << 2 xor ~0b1010 to hex",
            "not (1 < 2) or 3! == 6 and cbrt(-27) != 3",
        )
        listOf(Calculator(Locale.US), Calculator(Locale.forLanguageTag("cs-CZ"))).forEach { calculator ->
            texts.forEach { text ->
                (1..text.length).map { text.substring(0, it) }.forEach { prefix ->
                    val answer = calculator.evaluate(prefix)
                    if (isUnfinished(prefix)) assertNull("'$prefix' is unfinished", answer)
                }
            }
        }
    }

    private companion object {
        const val SEED = 18
        const val TEXTS = 4_000
        const val MAX_PIECES = 14
        const val NANOS_PER_MILLI = 1_000_000L
        const val LIMIT_NANOS = 250_000_000L
    }
}
