package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

private val widgetSearchNormalizer = TextNormalizer()

/**
 * Search key for app and widget labels. Case and accents fold away (`Café` and `cafe` match) so a typed
 * query hits the same provider the user sees, without a network lookup or a collator from another module.
 */
internal fun normalizedForWidgetSearch(value: String): String = widgetSearchNormalizer.index(value).compact

/** Blank queries match everything. Otherwise the app label or a widget label must contain [query]. */
internal fun matchesWidgetQuery(query: String, appLabel: String, widgetLabels: Iterable<String>): Boolean {
    val needle = normalizedForWidgetSearch(query.trim())
    if (needle.isEmpty()) return true
    val haystacks = listOf(appLabel) + widgetLabels
    return haystacks.any { normalizedForWidgetSearch(it).contains(needle) }
}
