package dev.sebesta.dastlauncher.data.search.tools

import java.text.DecimalFormatSymbols
import java.util.Locale

/** How a locale writes numbers: its decimal separator and, when it groups with a character, that character. */
internal class NumberLocale(val decimal: Char, val grouping: Char?) {
    companion object {
        val Default = NumberLocale(decimal = '.', grouping = ',')

        fun of(locale: Locale): NumberLocale {
            val symbols = DecimalFormatSymbols.getInstance(locale)
            return NumberLocale(symbols.decimalSeparator, symbols.groupingSeparator.takeUnless { it.isWhitespace() })
        }
    }
}
