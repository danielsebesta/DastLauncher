package dev.sebesta.dastlauncher.data.apps

import android.icu.lang.UCharacter
import android.icu.lang.UScript
import android.icu.text.AlphabeticIndex
import android.icu.text.Collator
import android.icu.text.RuleBasedCollator
import android.icu.text.Transliterator
import dev.sebesta.dastlauncher.core.model.AppSection
import java.util.Locale

/**
 * Sorting and sections for one system language list.
 *
 * Order comes from the collator of the first language, with numbers compared by value. Sections come from the
 * platform's alphabetic index for that language, extended with the letters of every other listed language and always
 * with Latin. A label whose first letter belongs to none of those scripts is transliterated to Latin first. Labels that
 * start with anything but a letter, or whose transliteration has no usable letter, go to [AppSection.OTHER], last.
 *
 * Not thread-safe: the index uses it from its single queue.
 */
internal class LabelCollation(
    val locales: List<Locale>,
    // Missing on some devices for some scripts; then those names go to the last section.
    private val toLatin: Transliterator? = systemTransliterator(),
) {
    private val primary = locales.firstOrNull() ?: Locale.ROOT

    private val collator: Collator = Collator.getInstance(primary).apply {
        (this as? RuleBasedCollator)?.numericCollation = true
    }.freeze()

    private val scripts: Set<Int> = buildSet {
        add(UScript.LATIN)
        locales.forEach { locale -> UScript.getCode(locale)?.let { addAll(it.asList()) } }
        removeAll(setOf(UScript.COMMON, UScript.INHERITED, UScript.UNKNOWN))
    }

    private val index: AlphabeticIndex.ImmutableIndex<Nothing> = AlphabeticIndex<Nothing>(primary).run {
        maxLabelCount = MAX_SECTIONS
        locales.drop(1).forEach { addLabels(it) }
        if (UScript.LATIN !in scriptsOf(primary)) addLabels(Locale.ENGLISH)
        buildImmutableIndex()
    }

    private val keys = HashMap<String, SortKey>()

    fun sortKey(label: String): SortKey = keys.getOrPut(label) { computeSortKey(label) }

    /** Normalized sort key persisted in the cold-start catalog snapshot. */
    fun normalizedKey(label: String): String {
        if (label.isEmpty()) return ""
        val text = if (isListedScript(label)) label else toLatin?.transliterate(label) ?: label
        return text.lowercase(primary)
    }

    private fun computeSortKey(label: String): SortKey {
        if (!UCharacter.isLetter(label.codePointAt(0))) return otherKey(label)
        val text = if (isListedScript(label)) label else toLatin?.transliterate(label) ?: label
        if (text.isEmpty() || !UCharacter.isLetter(text.codePointAt(0)) || !isListedScript(text)) return otherKey(text)
        val bucketIndex = index.getBucketIndex(text)
        val bucket = index.getBucket(bucketIndex)
        if (bucket.labelType != AlphabeticIndex.Bucket.LabelType.NORMAL) return otherKey(text)
        return SortKey(sectionName(bucket.label), bucketIndex, collator.getCollationKey(text))
    }

    private fun isListedScript(text: String): Boolean = UScript.getScript(text.codePointAt(0)) in scripts

    private fun otherKey(text: String) = SortKey(AppSection.OTHER, Int.MAX_VALUE, collator.getCollationKey(text))

    // The index labels digraphs in capitals ("CH"); a section reads like a letter ("Ch").
    private fun sectionName(label: String): String =
        if (label.codePointCount(0, label.length) <= 1) {
            label
        } else {
            label.lowercase(primary).replaceFirstChar { it.titlecase(primary) }
        }

    private fun scriptsOf(locale: Locale): List<Int> = UScript.getCode(locale)?.asList().orEmpty()

    companion object {
        private const val ANY_TO_LATIN = "Any-Latin"

        fun systemTransliterator(): Transliterator? =
            runCatching { Transliterator.getInstance(ANY_TO_LATIN) }.getOrNull()

        // CLDR gives Czech 31 letters; a second script roughly doubles that.
        private const val MAX_SECTIONS = 300
    }
}
