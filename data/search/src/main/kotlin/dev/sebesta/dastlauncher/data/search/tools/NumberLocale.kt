package dev.sebesta.dastlauncher.data.search.tools

import java.text.DecimalFormatSymbols
import java.util.Locale

internal class NumberLocale(val decimal: Char, val grouping: Char?) {
    companion object {
        val Default = NumberLocale(decimal = '.', grouping = ',')

        fun of(locale: Locale): NumberLocale {
            val symbols = DecimalFormatSymbols.getInstance(locale)
            return NumberLocale(symbols.decimalSeparator, symbols.groupingSeparator.takeUnless { it.isWhitespace() })
        }
    }
}
