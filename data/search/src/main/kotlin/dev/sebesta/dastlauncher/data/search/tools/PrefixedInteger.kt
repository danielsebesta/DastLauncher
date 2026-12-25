package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.math.BigInteger

internal object PrefixedInteger {
    private const val PREFIX_LENGTH = 2

    fun scan(text: String, at: Int): NumberScanner.Scanned? {
        val base = if (text[at] == '0') NumberBase.ofPrefix(text.getOrNull(at + 1)) else null
        if (base == null) return null
        val start = at + PREFIX_LENGTH
        var end = start
        while (end < text.length && Character.digit(text[end], base.radix) >= 0) end++
        if (end == start) return null
        return NumberScanner.Scanned(BigDecimal(BigInteger(text.substring(start, end), base.radix)), end)
    }
}
