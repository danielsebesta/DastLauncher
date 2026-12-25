package dev.sebesta.dastlauncher.data.search.tools

enum class NumberBase(val radix: Int, val prefix: String) {
    Decimal(radix = 10, prefix = ""),
    Hexadecimal(radix = 16, prefix = "0x"),
    Binary(radix = 2, prefix = "0b"),
    Octal(radix = 8, prefix = "0o"),
    ;

    companion object {
        internal fun ofPrefix(letter: Char?): NumberBase? = when (letter) {
            'x', 'X' -> Hexadecimal
            'b', 'B' -> Binary
            'o', 'O' -> Octal
            else -> null
        }

        internal fun ofRadix(radix: Int): NumberBase? = entries.firstOrNull { it.radix == radix }
    }
}
