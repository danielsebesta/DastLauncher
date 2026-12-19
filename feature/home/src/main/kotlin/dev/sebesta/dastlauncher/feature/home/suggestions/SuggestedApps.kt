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

/**
 * The favourites block holds at most this many rows in total: the user's pinned favourites and folders first, then
 * suggestions filling the end up to the cap (parity H5). A soft cap on the whole block, so a home with few favourites
 * still gets helpful suggestions while a home that already pins six rows stays exactly as the user arranged it.
 */
internal const val SUGGESTED_APPS_SOFT_CAP = 6

/**
 * The most-used apps that fill the end of the favourites block (parity H5).
 *
 * Candidates are the index [entries] the launch [history] knows, ranked by decayed score descending, then last
 * launch descending, then label with [labelComparator], then label, profile kind, profile serial, package and
 * activity, so the order is deterministic from run to run. An entry is left out when it is private or DastLauncher's
 * own entry, is hidden at any level, is already a favourite or a folder member under its library key (so a clone
 * copy of a favourite is out too), was dismissed, or has no positive recorded score. Extras of one library key,
 * such as two clones of one app, keep only the highest-ranked entry. At most
 * `softCap - favouriteItems.size` suggestions are returned, so dismissing one lets the next most-used app in.
 */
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

            // A shortcut favourite holds a slot of the block like any other row, but takes no app out
            // of the candidates: its owning app can still be suggested on its own merits.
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

/** The decayed launch score of every recorded app by its library key; an unrecorded app reads 0 through the map. */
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
