package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.core.model.AppSection
import java.util.Locale

/**
 * Flat picker rows plus letter-rail jump targets. Apps stay grouped under letter section headers so the list
 * matches the home list style without importing home's rail or section builders (module boundary).
 */
internal data class WidgetPickerListModel(
    val entries: List<WidgetPickerListEntry>,
    val letters: List<String>,
    val letterFirstIndexes: Map<String, Int>,
) {
    fun firstIndexFor(letter: String): Int? = letterFirstIndexes[letter]
}

internal sealed interface WidgetPickerListEntry {
    data object SuggestionsHeader : WidgetPickerListEntry

    data class LetterHeader(val letter: String) : WidgetPickerListEntry

    data class AppHeader(val group: WidgetProviderGroup, val suggested: Boolean) : WidgetPickerListEntry

    data class Provider(
        val group: WidgetProviderGroup,
        val item: WidgetProviderItem,
        val suggested: Boolean,
    ) : WidgetPickerListEntry
}

/**
 * Builds the list and rail letters. Groups are sorted by section letter ( [AppSection.OTHER] last), then
 * app label, matching the home list's letter order without importing home code.
 */
internal fun widgetPickerListModel(
    groups: List<WidgetProviderGroup>,
    suggestions: List<WidgetProviderGroup> = emptyList(),
    expandedKeys: Set<String> = emptySet(),
): WidgetPickerListModel {
    if (groups.isEmpty()) {
        return WidgetPickerListModel(entries = emptyList(), letters = emptyList(), letterFirstIndexes = emptyMap())
    }
    val sorted = groups.sortedWith(
        compareBy<WidgetProviderGroup> { group ->
            if (sectionLetter(group.appLabel) == AppSection.OTHER) 1 else 0
        }.thenBy { sectionLetter(it.appLabel) }
            .thenBy { it.appLabel.lowercase(Locale.getDefault()) },
    )
    val entries = mutableListOf<WidgetPickerListEntry>()
    val letters = mutableListOf<String>()
    val letterFirstIndexes = linkedMapOf<String, Int>()
    if (suggestions.isNotEmpty()) {
        letterFirstIndexes[SUGGESTIONS_RAIL_LETTER] = 0
        letters += SUGGESTIONS_RAIL_LETTER
        entries += WidgetPickerListEntry.SuggestionsHeader
        suggestions.forEach { group -> appendGroup(entries, group, suggested = true, expandedKeys) }
    }
    var currentLetter: String? = null
    for (group in sorted) {
        val letter = sectionLetter(group.appLabel)
        if (letter != currentLetter) {
            currentLetter = letter
            letterFirstIndexes[letter] = entries.size
            letters += letter
            entries += WidgetPickerListEntry.LetterHeader(letter)
        }
        appendGroup(entries, group, suggested = false, expandedKeys)
    }
    return WidgetPickerListModel(
        entries = entries,
        letters = letters,
        letterFirstIndexes = letterFirstIndexes,
    )
}

private fun appendGroup(
    entries: MutableList<WidgetPickerListEntry>,
    group: WidgetProviderGroup,
    suggested: Boolean,
    expandedKeys: Set<String>,
) {
    entries += WidgetPickerListEntry.AppHeader(group, suggested)
    if (group.pickerGroupKey() in expandedKeys) {
        group.providers.forEach { entries += WidgetPickerListEntry.Provider(group, it, suggested) }
    }
}

/**
 * First letter of [label] for section headers and the rail. Digraph sections (Czech "Ch") need the app-index
 * collator in `data/apps`, which is not public across modules — plain first-letter here; wish-list that API
 * if picker and home must share buckets exactly.
 */
internal fun sectionLetter(label: String, locale: Locale = Locale.getDefault()): String {
    val trimmed = label.trim()
    if (trimmed.isEmpty()) return AppSection.OTHER
    val first = trimmed.codePointAt(0)
    if (!Character.isLetter(first)) return AppSection.OTHER
    val letter = String(Character.toChars(first))
    return letter.lowercase(locale).replaceFirstChar { it.titlecase(locale) }
}
