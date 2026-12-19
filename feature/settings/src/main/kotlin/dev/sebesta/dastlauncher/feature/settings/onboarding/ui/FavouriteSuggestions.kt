package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal object FavouriteSuggestions {
    const val LIMIT = 4

    fun of(entries: List<AppEntry>, defaultPackages: List<String?> = emptyList()): List<AppEntryId> =
        EssentialGroups
            .mapIndexedNotNull { index, group -> preferredEntry(entries, group, defaultPackages.getOrNull(index)) }
            .take(LIMIT)
            .map { it.id }

    private fun preferredEntry(entries: List<AppEntry>, group: List<String>, defaultPackage: String?): AppEntry? {
        val byDefault = if (defaultPackage == null) {
            emptyList()
        } else {
            entries.filter { it.id.packageName == defaultPackage }
        }
        val candidates = byDefault.ifEmpty { entries.filter { it.id.packageName in group } }
        return candidates.firstOrNull { it.profileKind == ProfileKind.Personal } ?: candidates.firstOrNull()
    }
}

internal fun AppIndex.pickableApps(): List<AppEntry> = entries.filter { !it.isSuspended && !it.isArchived }

private val EssentialGroups = listOf(
    listOf("com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer", "com.oneplus.dialer"),
    listOf(
        "com.android.mms",
        "com.google.android.apps.messaging",
        "com.samsung.android.messaging",
        "com.android.messaging",
    ),
    listOf(
        "com.android.camera",
        "com.android.camera2",
        "com.google.android.GoogleCamera",
        "com.sec.android.app.camera",
    ),
    listOf(
        "com.android.chrome",
        "org.mozilla.firefox",
        "com.sec.android.app.sbrowser",
        "com.brave.browser",
    ),
)
