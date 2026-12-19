package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.HiddenApp
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

internal data class AppCustomisation(
    private val labels: Map<EntryKey, String> = emptyMap(),
    private val hidden: Map<EntryKey, HiddenLevel> = emptyMap(),
) {
    fun labelOf(packageName: String, activityClass: String, profile: ProfileKind): String? {
        if (profile == ProfileKind.Private) return null
        return labels[EntryKey(packageName, activityClass, profile.storedProfile())]
    }

    fun hiddenLevelOf(packageName: String, activityClass: String, profile: ProfileKind): HiddenLevel {
        if (profile == ProfileKind.Private) return HiddenLevel.Shown
        return hidden[EntryKey(packageName, activityClass, profile.storedProfile())] ?: HiddenLevel.Shown
    }

    override fun toString(): String = "AppCustomisation(labelCount=${labels.size}, hiddenCount=${hidden.size})"
}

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

internal data class EntryKey(
    val packageName: String,
    val activityClass: String,
    val profile: StoredProfileKind,
) {
    override fun toString(): String = "EntryKey(profile=$profile)"
}
