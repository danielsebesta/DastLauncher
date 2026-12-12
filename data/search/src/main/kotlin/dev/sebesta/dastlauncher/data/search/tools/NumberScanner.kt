package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal

/** Reads numbers as typed, under the locale's separator rules (rule 48). */
internal class NumberScanner(private val locale: NumberLocale) {
    class Scanned(val value: BigDecimal, val end: Int)

    /**
     * Reads the number that starts at [from], or returns null when there is none or it is malformed (two decimal
     * separators). Spaces between groups of three digits are ignored. With [stopAtSeparatorComma] a comma stops the
     * number unless it groups exactly three digits: inside a function call in a comma-separated locale the comma
     * separates arguments, so `max(1,000,2)` reads 1000 and 2 (rule 48).
     */
    fun scan(text: String, from: Int, stopAtSeparatorComma: Boolean = false): Scanned? {
        val lexeme = StringBuilder()
        var i = from
        var digitRun = 0
        var spaced = false
        var hasSeparator = false
        while (i < text.length) {
            val c = text[i]
            when {
                c.isAsciiDigit() -> {
                    lexeme.append(c)
                    digitRun++
                    i++
                }

                (c == '.' || c == ',') && !(stopAtSeparatorComma && c == ',' && !isGroupingComma(text, i)) -> {
                    lexeme.append(c)
                    hasSeparator = true
                    digitRun = 0
                    i++
                }

                isGroupSpace(text, i, digitRun, spaced, hasSeparator) -> {
                    spaced = true
                    digitRun = 0
                    i++
                }

                else -> break
            }
        }
        val value = interpret(lexeme.toString()) ?: return null
        return Scanned(value, i)
    }

    /** A comma groups when exactly three digits follow it and the fourth character is not a digit. */
    private fun isGroupingComma(text: String, at: Int): Boolean {
        val threeDigits = (1..GROUP).all { text.getOrNull(at + it)?.isAsciiDigit() == true }
        return threeDigits && text.getOrNull(at + GROUP + 1)?.isAsciiDigit() != true
    }

    private fun isGroupSpace(text: String, at: Int, digitRun: Int, spaced: Boolean, hasSeparator: Boolean): Boolean {
        if (!text[at].isSpaceLike() || hasSeparator) return false
        val validRun = if (spaced) digitRun == GROUP else digitRun in 1..GROUP
        val digitsAfter = (1..GROUP).all { text.getOrNull(at + it)?.isAsciiDigit() == true }
        return validRun && digitsAfter && text.getOrNull(at + GROUP + 1)?.isAsciiDigit() != true
    }

    private fun interpret(lexeme: String): BigDecimal? {
        if (lexeme.none { it.isAsciiDigit() }) return null
        val cleaned = StringBuilder(lexeme.length)
        var decimals = 0
        for ((index, c) in lexeme.withIndex()) {
            if (c != '.' && c != ',') {
                cleaned.append(c)
            } else if (isDecimal(lexeme, index)) {
                decimals++
                cleaned.append('.')
            }
        }
        return if (decimals > 1) null else BigDecimal(cleaned.toString())
    }

    private fun isDecimal(lexeme: String, at: Int): Boolean {
        val c = lexeme[at]
        if (c == locale.decimal) return true
        if (c != locale.grouping) return true
        var digits = 0
        while (at + 1 + digits < lexeme.length && lexeme[at + 1 + digits].isAsciiDigit()) digits++
        return digits != GROUP
    }

    private fun Char.isAsciiDigit() = this in '0'..'9'

    private fun Char.isSpaceLike() = this == ' ' || this == '\u00A0' || this == '\u202F'

    private companion object {
        const val GROUP = 3
    }
}
