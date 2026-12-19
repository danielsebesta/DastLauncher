package dev.sebesta.dastlauncher.feature.home.suggestions

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import java.text.Collator
import java.util.Locale

internal const val SUGGESTED_APPS_SOFT_CAP = 6

internal fun suggestedApps(
    entries: List<AppEntry>,
    history: List<LaunchHistoryEntry>,
    favouriteItems: List<HomeFavourite>,
    dismissedKeys: Set<AppKey>,
    enabled: Boolean,
    labelComparator: Collator = Collator.getInstance(Locale.getDefault()),
    softCap: Int = SUGGESTED_APPS_SOFT_CAP,
): List<AppEntry> {
    if (!enabled) return emptyList()
    val slots = softCap - favouriteItems.size
    if (slots <= 0) return emptyList()

    val byKey = entries.filter { entry ->
        entry.profileKind != ProfileKind.Private && !entry.isSelf && entry.hiddenLevel == HiddenLevel.Shown
    }.groupBy { it.libraryKey() }
    val takenKeys = favouriteItems.flatMap { item ->
        when (item) {
            is HomeFavourite.App -> listOf(item.entry.libraryKey())

            is HomeFavourite.Shortcut -> emptyList()

            is HomeFavourite.Folder -> item.members.filterIsInstance<HomeFolderMember.App>()
                .map { it.entry.libraryKey() }
        }
    }.toSet()

    val ranked = history.asSequence()
        .filter { it.score > 0.0 && it.key !in dismissedKeys && it.key !in takenKeys }
        .flatMap { standing -> byKey[standing.key].orEmpty().map { entry -> standing to entry } }
        .sortedWith(suggestionOrder(labelComparator))
        .map { (_, entry) -> entry }
    val seen = mutableSetOf<AppKey>()
    return ranked.filter { seen.add(it.libraryKey()) }.take(slots).toList()
}

internal fun launchScores(history: List<LaunchHistoryEntry>): Map<AppKey, Double> =
    history.associate { it.key to it.score }

private fun suggestionOrder(labelComparator: Collator): Comparator<Pair<LaunchHistoryEntry, AppEntry>> =
    compareByDescending<Pair<LaunchHistoryEntry, AppEntry>> { it.first.score }
        .thenByDescending { it.first.lastLaunchedMillis }
        .thenComparator { a, b -> labelComparator.compare(a.second.label, b.second.label) }
        .thenBy { it.second.label }
        .thenBy { it.second.profileKind }
        .thenBy { it.second.id.profileSerial }
        .thenBy { it.second.id.packageName }
        .thenBy { it.second.id.activityName }
