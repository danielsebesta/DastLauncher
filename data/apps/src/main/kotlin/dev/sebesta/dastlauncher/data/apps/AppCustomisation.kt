package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * What the user changed about entries: their names and how much of them shows. The index applies it, so the app list,
 * the rail, search and favourites agree on the name and the sort order (app index rules 29 and 31).
 *
 * Keys are the identity the library stores: the package, the activity and the profile kind, where a clone profile
 * counts as work. Private entries never reach it, because nothing about them is written.
 */
internal data class AppCustomisation(
    private val labels: Map<EntryKey, String> = emptyMap(),
    private val hidden: Map<EntryKey, HiddenLevel> = emptyMap(),
) {
    fun labelOf(packageName: String, activityClass: String, profile: ProfileKind): String? =
        labels[EntryKey(packageName, activityClass, profile.storedProfile())]

    fun hiddenLevelOf(packageName: String, activityClass: String, profile: ProfileKind): HiddenLevel =
        hidden[EntryKey(packageName, activityClass, profile.storedProfile())] ?: HiddenLevel.Shown
}

/** The customisation the library holds now. Shortcut labels belong to shortcuts, so they are left out. */
internal fun customisationOf(labels: List<CustomLabel>, hidden: List<HiddenApp>): AppCustomisation =
    AppCustomisation(
        labels = labels.mapNotNull { label ->
            val key = (label.target as? LibraryTarget.App)?.key ?: return@mapNotNull null
            EntryKey(key.packageName, key.activityClass, key.profile) to label.label
        }.toMap(),
        hidden = hidden.associate { app ->
            EntryKey(app.key.packageName, app.key.activityClass, app.key.profile) to app.level.modelLevel()
        },
    )

/** The identity the library writes: package, activity and profile kind. */
internal data class EntryKey(
    val packageName: String,
    val activityClass: String,
    val profile: StoredProfileKind,
)
