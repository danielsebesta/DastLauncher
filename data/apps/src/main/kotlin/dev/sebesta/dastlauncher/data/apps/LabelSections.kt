package dev.sebesta.dastlauncher.data.apps

import android.content.res.Resources
import javax.inject.Inject
import javax.inject.Singleton

interface LabelSections {
    fun sectionOf(label: String): String

    fun compare(first: String, second: String): Int

    val labelComparator: Comparator<String> get() = Comparator { first, second -> compare(first, second) }
}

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
