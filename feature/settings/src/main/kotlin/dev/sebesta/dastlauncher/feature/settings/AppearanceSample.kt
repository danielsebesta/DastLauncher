package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfile

private const val SAMPLE_APP_COUNT = 3

internal fun AppIndex.appearanceSample(favourites: List<FavouriteItem>): List<AppEntry> {
    val available = entries.filter {
        it.profileKind == ProfileKind.Personal && it.hiddenLevel == HiddenLevel.Shown &&
            !it.isSuspended && !it.isArchived && !it.isProfilePaused
    }
    val pinned = favourites.asSequence().filterIsInstance<FavouriteItem.App>()
        .map { it.key }.filter { it.profile == LibraryProfile.Personal }
        .mapNotNull { key ->
            available.firstOrNull { it.id.packageName == key.packageName && it.id.activityName == key.activityClass }
        }
    return (pinned + available.asSequence()).distinctBy { it.id }.take(SAMPLE_APP_COUNT).toList()
}
