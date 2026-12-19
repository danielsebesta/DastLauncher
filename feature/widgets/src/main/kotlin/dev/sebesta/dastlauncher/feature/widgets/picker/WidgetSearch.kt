package dev.sebesta.dastlauncher.feature.widgets.picker

import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer

private val widgetSearchNormalizer = TextNormalizer()

internal fun normalizedForWidgetSearch(value: String): String = widgetSearchNormalizer.index(value).compact

internal fun matchesWidgetQuery(query: String, appLabel: String, widgetLabels: Iterable<String>): Boolean {
    val needle = normalizedForWidgetSearch(query.trim())
    if (needle.isEmpty()) return true
    val haystacks = listOf(appLabel) + widgetLabels
    return haystacks.any { normalizedForWidgetSearch(it).contains(needle) }
}
