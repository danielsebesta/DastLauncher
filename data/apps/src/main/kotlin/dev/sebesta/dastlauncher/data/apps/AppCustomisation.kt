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
    fun labelOf(packageName: String, activityClass: String, profile: ProfileKind): String? {
        // Private entries have no customisation (app index rule 56), whatever a stored value may claim.
        if (profile == ProfileKind.Private) return null
        return labels[EntryKey(packageName, activityClass, profile.storedProfile())]
    }

    fun hiddenLevelOf(packageName: String, activityClass: String, profile: ProfileKind): HiddenLevel {
        if (profile == ProfileKind.Private) return HiddenLevel.Shown
        return hidden[EntryKey(packageName, activityClass, profile.storedProfile())] ?: HiddenLevel.Shown
    }

    /** Counts only: a custom label is user text and must not reach a log line through this value. */
    override fun toString(): String = "AppCustomisation(labelCount=${labels.size}, hiddenCount=${hidden.size})"
}

/** The customisation the library holds now. Shortcut labels belong to shortcuts, so they are left out. */
internal fun customisationOf(labels: List<CustomLabel>, hidden: List<HiddenApp>): AppCustomisation =
    AppCustomisation(
        labels = labels.mapNotNull { label ->
            val key = (label.target as? LibraryTarget.App)?.key ?: return@mapNotNull null
            if (key.profile == StoredProfileKind.Private) return@mapNotNull null
            EntryKey(key.packageName, key.activityClass, key.profile) to label.label
        }.toMap(),
        hidden = hidden
            .filterNot { it.key.profile == StoredProfileKind.Private }
            .associate { app ->
                EntryKey(app.key.packageName, app.key.activityClass, app.key.profile) to app.level.modelLevel()
            },
    )

/** The identity the library writes: package, activity and profile kind. */
internal data class EntryKey(
    val packageName: String,
    val activityClass: String,
    val profile: StoredProfileKind,
) {
    /** The profile only: a package or activity name must not reach a log line through this key. */
    override fun toString(): String = "EntryKey(profile=$profile)"
}
