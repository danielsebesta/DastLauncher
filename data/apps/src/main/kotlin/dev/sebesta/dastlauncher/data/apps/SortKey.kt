package dev.sebesta.dastlauncher.data.apps

import android.icu.text.CollationKey

/**
 * Where a label sorts: [sectionOrder] places its section, [collationKey] orders it within the section. Both come from
 * the same text, the transliteration when the label's script is not one of the system languages'.
 */
internal class SortKey(
    val section: String,
    val sectionOrder: Int,
    val collationKey: CollationKey,
)
