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
 * Builds the list and rail letters. Groups are sorted by app label with the supplied locale, with
 * [AppSection.OTHER] last, without importing home code.
 */
internal fun widgetPickerListModel(
    groups: List<WidgetProviderGroup>,
    suggestions: List<WidgetProviderGroup>,
    expandedKeys: Set<String>,
    locale: Locale,
): WidgetPickerListModel {
    if (groups.isEmpty()) {
        return WidgetPickerListModel(entries = emptyList(), letters = emptyList(), letterFirstIndexes = emptyMap())
    }
    val collator = widgetLabelCollator(locale)
    // Collation interleaves accented and plain first letters ("Abc", "Ábc", "Apple"), so a letter can
    // recur after another section. Headers, rail letters and groups must still be unique: the picker
    // list keys rows by them, and a duplicate key crashes the LazyColumn.
    val sorted = groups.distinctBy { it.pickerGroupKey() }.sortedWith(
        compareBy<WidgetProviderGroup> { group ->
            if (sectionLetter(group.appLabel, locale) == AppSection.OTHER) 1 else 0
        }.thenBy { collator.getCollationKey(it.appLabel) }
            .thenBy { it.packageName },
    )
    val entries = mutableListOf<WidgetPickerListEntry>()
    val letters = mutableListOf<String>()
    val letterFirstIndexes = linkedMapOf<String, Int>()
    if (suggestions.isNotEmpty()) {
        letterFirstIndexes[SUGGESTIONS_RAIL_LETTER] = 0
        letters += SUGGESTIONS_RAIL_LETTER
        entries += WidgetPickerListEntry.SuggestionsHeader
        suggestions.distinctBy { it.pickerGroupKey() }
            .forEach { group -> appendGroup(entries, group, suggested = true, expandedKeys) }
    }
    val seenLetters = letters.toMutableSet()
    for (group in sorted) {
        val letter = sectionLetter(group.appLabel, locale)
        if (seenLetters.add(letter)) {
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
        group.providers
            .distinctBy { it.selection.info.provider.flattenToString() }
            .forEach { entries += WidgetPickerListEntry.Provider(group, it, suggested) }
    }
}

/**
 * First letter of [label] for section headers and the rail. Digraph sections (Czech "Ch") need the app-index
 * collator in `data/apps`, which is not public across modules — plain first-letter here; wish-list that API
 * if picker and home must share buckets exactly.
 */
internal fun sectionLetter(label: String, locale: Locale): String {
    val trimmed = label.trim()
    if (trimmed.isEmpty()) return AppSection.OTHER
    val first = trimmed.codePointAt(0)
    if (!Character.isLetter(first)) return AppSection.OTHER
    val letter = String(Character.toChars(first))
    return letter.lowercase(locale).replaceFirstChar { it.titlecase(locale) }
}
