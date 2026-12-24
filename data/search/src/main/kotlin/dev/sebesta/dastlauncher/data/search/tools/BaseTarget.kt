package dev.sebesta.dastlauncher.data.search.tools

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

internal class BaseTarget private constructor(val expression: String, val radix: Int) {
    class Finder {
        private val normalizer = TextNormalizer()

        fun find(text: String): BaseTarget? {
            val (before, word) = splitLastWord(text) ?: return null
            val folded = normalizer.foldText(word)
            return ADVERBS[folded]?.let { BaseTarget(before, it.radix) }
                ?: NAMES[folded]?.let { afterSeparator(before, it.radix) }
                ?: counted(before, folded)
        }

        private fun counted(before: String, folded: String): BaseTarget? {
            val radix = folded.toIntOrNull()?.takeIf { it in RADIXES } ?: return null
            val counted = splitLastWord(before)?.takeIf { normalizer.foldText(it.second) in BASE_WORDS }?.first
                ?: return null
            return afterSeparator(counted, radix) ?: BaseTarget(counted, radix)
        }

        private fun afterSeparator(text: String, radix: Int): BaseTarget? {
            val (before, separator) = splitLastWord(text) ?: return null
            return BaseTarget(before, radix).takeIf { normalizer.foldText(separator) in SEPARATORS }
        }

        private fun splitLastWord(text: String): Pair<String, String>? {
            val trimmed = text.trimEnd()
            val space = trimmed.indexOfLast { it.isWhitespace() }
            if (space <= 0) return null
            return trimmed.substring(0, space).trimEnd() to trimmed.substring(space + 1)
        }
    }

    private companion object {
        val RADIXES = 2..36
        val SEPARATORS = setOf("to", "in", "as", "na", "do", "v", ">", "→", "=")
        val BASE_WORDS = setOf("base", "zaklad", "zakladu", "soustava", "soustavy", "soustave")

        val NAMES = mapOf(
            "hex" to NumberBase.Hexadecimal,
            "hexa" to NumberBase.Hexadecimal,
            "hexadecimal" to NumberBase.Hexadecimal,
            "bin" to NumberBase.Binary,
            "binary" to NumberBase.Binary,
            "oct" to NumberBase.Octal,
            "octal" to NumberBase.Octal,
            "dec" to NumberBase.Decimal,
            "decimal" to NumberBase.Decimal,
        )

        val ADVERBS = mapOf(
            "hexadecimalne" to NumberBase.Hexadecimal,
            "sestnactkove" to NumberBase.Hexadecimal,
            "binarne" to NumberBase.Binary,
            "dvojkove" to NumberBase.Binary,
            "oktalove" to NumberBase.Octal,
            "osmickove" to NumberBase.Octal,
            "desitkove" to NumberBase.Decimal,
        )
    }
}
