package dev.sebesta.dastlauncher.data.apps

import android.content.res.Resources
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Where a label that is not an app entry files and sorts: the same section and the same order the app
 * index gives an app with that label. Listed shortcuts merge into the alphabetical list through this, so
 * a PWA named "Čtečka" files under Č and sorts beside the apps there, digraphs, transliteration and the
 * "#" section included, instead of through a second collation that would drift from the index's.
 */
interface LabelSections {
    /** The section label for [label], such as "A", "Ch" or "#". */
    fun sectionOf(label: String): String

    /** Orders two labels as the index orders two entries with those labels inside one section. */
    fun compare(first: String, second: String): Int

    /** [compare] as a comparator, for sorting rows by their shown label. */
    val labelComparator: Comparator<String> get() = Comparator { first, second -> compare(first, second) }
}

/**
 * [LabelSections] over the index's own [LabelCollation], built from the same system language list
 * [AndroidAppPlatform.locales] reads, so the two collations cannot disagree about the languages. The
 * collation is rebuilt when that list changes; every call is synchronized because [LabelCollation] is
 * documented as not thread-safe and home assembles rows off the main thread.
 */
@Singleton
internal class SystemLabelSections @Inject constructor() : LabelSections {
    private var collation: LabelCollation? = null

    @Synchronized
    override fun sectionOf(label: String): String = current().sortKey(label).section

    @Synchronized
    override fun compare(first: String, second: String): Int {
        val collation = current()
        val bySection = collation.sortKey(first).sectionOrder.compareTo(collation.sortKey(second).sectionOrder)
        if (bySection != 0) return bySection
        return collation.sortKey(first).collationKey.compareTo(collation.sortKey(second).collationKey)
    }

    private fun current(): LabelCollation {
        val locales = Resources.getSystem().configuration.locales.let { list ->
            List(list.size()) { index -> list[index] }
        }
        val existing = collation
        if (existing != null && existing.locales == locales) return existing
        return LabelCollation(locales).also { collation = it }
    }
}
