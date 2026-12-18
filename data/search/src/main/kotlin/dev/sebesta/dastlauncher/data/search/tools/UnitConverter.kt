package dev.sebesta.dastlauncher.data.search.tools

import java.math.BigDecimal
import java.util.Locale
import kotlin.math.abs
import kotlin.math.log10

/** The unit converter of rules 51 to 53. */
class UnitConverter(locale: Locale) {
    private val numberLocale = NumberLocale.of(locale)
    private val numbers = NumberScanner(numberLocale)
    private val formatter = NumberFormatter(numberLocale)
    private val preferredSystem = MeasurementSystem.of(locale)

    /** Null for text that is not a quantity: a number, a unit, and optionally a target after "to", "in" and so on. */
    fun convert(text: String): ConversionResult? {
        if (text.length > MAX_LENGTH) return null
        val quantity = parseQuantity(text.trim()) ?: return null
        // Below absolute zero there is nothing to convert; a non-finite value has no readable lines.
        if (!quantity.value.isFinite()) return null
        if (quantity.source.dimension == Dimension.Temperature &&
            quantity.source.toBase(quantity.value) < -ABSOLUTE_ZERO_TOLERANCE
        ) {
            return null
        }
        val targets = quantity.target?.let { listOf(it) } ?: defaultTargets(quantity)
        if (targets.isEmpty()) return null
        val base = quantity.source.toBase(quantity.value)
        return ConversionResult(
            quantity = "${formatter.formatExact(quantity.scanned)} ${quantity.source.symbol}",
            lines = targets.map { ConversionLine(format(it.fromBase(base)), it.symbol) },
        )
    }

    /** [value] is the conversion arithmetic; [scanned] is the same number exactly as read, for the echo. */
    private class Quantity(val value: Double, val scanned: BigDecimal, val source: UnitDef, val target: UnitDef?)

    private fun parseQuantity(text: String): Quantity? {
        val negative = text.startsWith('-') || text.startsWith('−')
        val scanned = scanNumber(text, if (negative) 1 else 0) ?: return null
        val rest = text.substring(scanned.end).trim()
        if (rest.isEmpty()) return null
        val signed = if (negative) scanned.value.negate() else scanned.value
        return UnitCatalog.find(rest)?.let { Quantity(signed.toDouble(), signed, it, null) }
            ?: explicitTarget(signed.toDouble(), signed, rest)
    }

    private fun scanNumber(text: String, start: Int): NumberScanner.Scanned? {
        val first = text.getOrNull(start) ?: return null
        if (!first.isDigit() && first != '.' && first != ',') return null
        return numbers.scan(text, start)
    }

    private fun explicitTarget(value: Double, scanned: BigDecimal, rest: String): Quantity? =
        splits(rest).firstNotNullOfOrNull { (source, target) ->
            val from = UnitCatalog.find(source)
            val to = UnitCatalog.find(target)
            if (from != null && to != null && from.dimension == to.dimension) {
                Quantity(value, scanned, from, to)
            } else {
                null
            }
        }

    /** Every way to cut the text at a separator: the symbols `>`, `→` and `=`, or a word set apart by spaces. */
    private fun splits(rest: String): List<Pair<String, String>> {
        val cuts = ArrayList<Pair<String, String>>()
        for ((index, c) in rest.withIndex()) {
            if (c == '>' || c == '→' || c == '=') cuts += rest.substring(0, index) to rest.substring(index + 1)
        }
        for (match in SEPARATOR_WORDS.findAll(rest)) {
            cuts += rest.substring(0, match.range.first) to rest.substring(match.range.last + 1)
        }
        return cuts
    }

    private fun defaultTargets(quantity: Quantity): List<UnitDef> {
        val candidates = UnitCatalog.all.filter {
            it.listed && it.dimension == quantity.source.dimension && it != quantity.source
        }
        val base = quantity.source.toBase(quantity.value)
        return candidates
            .withIndex()
            .sortedWith(
                compareBy<IndexedValue<UnitDef>> { systemRank(it.value) }
                    .thenBy { distanceFromReadable(it.value.fromBase(base)) }
                    .thenBy { it.index },
            )
            .take(MAX_LINES)
            .map { it.value }
    }

    private fun systemRank(unit: UnitDef): Int =
        if (unit.system == MeasurementSystem.Neutral || unit.system == preferredSystem) 0 else 1

    /** How far a value is from the range 1 to 1000, where a number reads well; compared on a log scale. */
    private fun distanceFromReadable(value: Double): Double {
        if (value == 0.0 || value.isNaN() || value.isInfinite()) return Double.MAX_VALUE
        val magnitude = log10(abs(value))
        return when {
            magnitude < 0 -> -magnitude
            magnitude >= READABLE_DIGITS -> magnitude - READABLE_DIGITS
            else -> 0.0
        }
    }

    private fun format(value: Double): String {
        if (value == 0.0 || !value.isFinite()) return "0"
        return formatter.format(BigDecimal(value.toString()), SIGNIFICANT_DIGITS)
    }

    private companion object {
        const val MAX_LINES = 4
        const val MAX_LENGTH = 512
        const val ABSOLUTE_ZERO_TOLERANCE = 1e-9
        const val SIGNIFICANT_DIGITS = 6
        const val READABLE_DIGITS = 3
        val SEPARATOR_WORDS = Regex("(?<=\\s)(?:to|in|na|do)(?=\\s)", RegexOption.IGNORE_CASE)
    }
}
