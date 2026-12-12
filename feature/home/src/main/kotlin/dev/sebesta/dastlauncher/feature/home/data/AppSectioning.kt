package dev.sebesta.dastlauncher.feature.home.data

import java.text.Collator
import java.text.Normalizer

internal const val SYMBOLS_SECTION = "#"

/**
 * Interim sectioning for [LauncherAppsHomeAppsSource]: accents fold to their letter and everything that is not
 * A to Z goes to "#". The app index replaces it with locale-aware sections (app index spec rules 20 to 27).
 */
internal fun sectionKey(label: String): String {
    val first = Normalizer.normalize(label.trim(), Normalizer.Form.NFD).firstOrNull() ?: return SYMBOLS_SECTION
    val letter = first.uppercaseChar()
    return if (letter in 'A'..'Z') letter.toString() else SYMBOLS_SECTION
}

internal fun sectionApps(apps: List<HomeApp>, collator: Collator = Collator.getInstance()): List<AppSection> =
    apps.sortedWith(compareBy(collator) { it.label })
        .groupBy { sectionKey(it.label) }
        .map { (key, members) -> AppSection(key, members) }
        .sortedWith(compareBy<AppSection> { it.key == SYMBOLS_SECTION }.thenBy { it.key })
