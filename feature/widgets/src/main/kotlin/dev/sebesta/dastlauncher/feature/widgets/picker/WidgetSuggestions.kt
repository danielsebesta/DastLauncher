package dev.sebesta.dastlauncher.feature.widgets.picker

import android.content.pm.ApplicationInfo
import dev.sebesta.dastlauncher.data.search.normalize.TextNormalizer
import java.util.Locale

internal const val SUGGESTIONS_RAIL_LETTER = "✦"

internal const val MAX_WIDGET_SUGGESTIONS = 8

internal enum class WidgetSuggestionCategory {
    Clock,
    Calendar,
    Weather,
    Notes,
    Wellbeing,
    Fitness,
    Media,
}

internal fun suggestWidgetGroups(
    groups: List<WidgetProviderGroup>,
    limit: Int = MAX_WIDGET_SUGGESTIONS,
): List<WidgetProviderGroup> {
    val cap = limit.coerceIn(0, MAX_WIDGET_SUGGESTIONS)
    return groups
        .asSequence()
        .filter { it.providers.isNotEmpty() }
        .mapNotNull { group -> classifyWidgetGroup(group)?.let { category -> category to group } }
        .sortedWith(suggestionOrder)
        .distinctBy { (_, group) -> group.packageName to group.profile }
        .take(cap)
        .map { it.second }
        .toList()
}

private val suggestionOrder =
    compareBy<Pair<WidgetSuggestionCategory, WidgetProviderGroup>>(
        { it.first.ordinal },
        { normalizedForWidgetSearch(it.second.appLabel) },
        { it.second.packageName },
        { it.second.profileKind.ordinal },
        { it.second.profile.hashCode() },
    )

private fun classifyWidgetGroup(group: WidgetProviderGroup): WidgetSuggestionCategory? {
    knownPackages[group.packageName.lowercase(Locale.ROOT)]?.let { return it }
    val normalized = suggestionNormalizer.foldText("${group.packageName} ${group.appLabel}")
        .lowercase(Locale.ROOT)
    val tokens = normalized.split(tokenSplit).filter { it.isNotEmpty() }
    return keywordCategory(normalized, tokens) ?: applicationCategory(group.appCategory)
}

private fun keywordCategory(normalized: String, tokens: List<String>): WidgetSuggestionCategory? =
    WidgetSuggestionCategory.entries.firstOrNull { category ->
        rules.getValue(category).matches(normalized, tokens)
    }

private fun applicationCategory(category: Int?): WidgetSuggestionCategory? = when (category) {
    ApplicationInfo.CATEGORY_AUDIO,
    ApplicationInfo.CATEGORY_VIDEO,
    -> WidgetSuggestionCategory.Media

    else -> null
}

private val tokenSplit = Regex("[^a-z0-9]+")
private val suggestionNormalizer = TextNormalizer()

private enum class TokenMatch { Exact, Prefix, Contains }

private data class TokenKeyword(val text: String, val match: TokenMatch) {
    fun matches(token: String): Boolean = when (match) {
        TokenMatch.Exact -> token == text
        TokenMatch.Prefix -> token.startsWith(text)
        TokenMatch.Contains -> token.contains(text)
    }
}

private data class CategoryRule(
    val keywords: List<TokenKeyword>,
    val phrases: List<String> = emptyList(),
) {
    fun matches(normalized: String, tokens: List<String>): Boolean =
        phrases.any { phraseInText(normalized, it) } || keywords.any { keyword -> tokens.any(keyword::matches) }
}

private fun phraseInText(normalized: String, phrase: String): Boolean {
    val pattern = Regex("(^|[^a-z0-9])${Regex.escape(phrase)}([^a-z0-9]|$)")
    return pattern.containsMatchIn(normalized)
}

private val rules: Map<WidgetSuggestionCategory, CategoryRule> = mapOf(
    WidgetSuggestionCategory.Clock to CategoryRule(
        keywords = listOf(
            TokenKeyword("clock", TokenMatch.Prefix),
            TokenKeyword("alarm", TokenMatch.Prefix),
            TokenKeyword("stopwatch", TokenMatch.Exact),
        ),
    ),
    WidgetSuggestionCategory.Calendar to CategoryRule(
        keywords = listOf(
            TokenKeyword("calendar", TokenMatch.Contains),
            TokenKeyword("agenda", TokenMatch.Exact),
        ),
    ),
    WidgetSuggestionCategory.Weather to CategoryRule(
        keywords = listOf(
            TokenKeyword("weather", TokenMatch.Contains),
            TokenKeyword("forecast", TokenMatch.Contains),
            TokenKeyword("meteo", TokenMatch.Prefix),
        ),
    ),
    WidgetSuggestionCategory.Notes to CategoryRule(
        keywords = listOf(
            TokenKeyword("note", TokenMatch.Prefix),
            TokenKeyword("memo", TokenMatch.Exact),
            TokenKeyword("keep", TokenMatch.Exact),
            TokenKeyword("onenote", TokenMatch.Exact),
        ),
    ),
    WidgetSuggestionCategory.Wellbeing to CategoryRule(
        keywords = listOf(
            TokenKeyword("wellbeing", TokenMatch.Contains),
            TokenKeyword("screentime", TokenMatch.Exact),
        ),
        phrases = listOf("screen time"),
    ),
    WidgetSuggestionCategory.Fitness to CategoryRule(
        keywords = listOf(
            TokenKeyword("fitness", TokenMatch.Contains),
            TokenKeyword("health", TokenMatch.Contains),
            TokenKeyword("workout", TokenMatch.Contains),
            TokenKeyword("fit", TokenMatch.Prefix),
            TokenKeyword("step", TokenMatch.Exact),
            TokenKeyword("steps", TokenMatch.Exact),
        ),
    ),
    WidgetSuggestionCategory.Media to CategoryRule(
        keywords = listOf(
            TokenKeyword("music", TokenMatch.Exact),
            TokenKeyword("spotify", TokenMatch.Contains),
            TokenKeyword("podcast", TokenMatch.Contains),
            TokenKeyword("audio", TokenMatch.Exact),
            TokenKeyword("media", TokenMatch.Exact),
        ),
    ),
)

private val knownPackages: Map<String, WidgetSuggestionCategory> = mapOf(
    "com.google.android.deskclock" to WidgetSuggestionCategory.Clock,
    "com.android.deskclock" to WidgetSuggestionCategory.Clock,
    "com.sec.android.app.clockpackage" to WidgetSuggestionCategory.Clock,
    "com.google.android.calendar" to WidgetSuggestionCategory.Calendar,
    "com.android.calendar" to WidgetSuggestionCategory.Calendar,
    "com.samsung.android.calendar" to WidgetSuggestionCategory.Calendar,
    "com.google.android.keep" to WidgetSuggestionCategory.Notes,
    "com.microsoft.office.onenote" to WidgetSuggestionCategory.Notes,
    "com.samsung.android.app.notes" to WidgetSuggestionCategory.Notes,
    "com.google.android.apps.wellbeing" to WidgetSuggestionCategory.Wellbeing,
    "com.google.android.apps.fitness" to WidgetSuggestionCategory.Fitness,
    "com.sec.android.app.shealth" to WidgetSuggestionCategory.Fitness,
    "com.spotify.music" to WidgetSuggestionCategory.Media,
    "com.google.android.apps.youtube.music" to WidgetSuggestionCategory.Media,
    "com.android.music" to WidgetSuggestionCategory.Media,
)
