package dev.sebesta.dastlauncher.data.apps

import android.icu.text.CollationKey

internal class SortKey(
    val section: String,
    val sectionOrder: Int,
    val collationKey: CollationKey,
)
