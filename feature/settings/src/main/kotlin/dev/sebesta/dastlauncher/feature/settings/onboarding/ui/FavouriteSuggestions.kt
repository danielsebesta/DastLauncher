package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

internal object FavouriteSuggestions {
    const val LIMIT = 4
    const val WITH_MOST_USED_LIMIT = 8

    fun essentials(entries: List<AppEntry>, defaults: List<List<DefaultApp>> = emptyList()): List<AppEntryId> {
        val personalFirst = entries.personalFirst()
        return EssentialGroups
            .mapIndexedNotNull { index, wellKnown ->
                defaults.getOrNull(index).orEmpty().firstNotNullOfOrNull(personalFirst::entryOf)
                    ?: personalFirst.firstOrNull { it.id.packageName in wellKnown }
            }
            .map { it.id }
            .distinctBy { it.packageName to it.profileSerial }
            .take(LIMIT)
    }

    fun withMostUsed(
        essentials: List<AppEntryId>,
        entries: List<AppEntry>,
        mostUsed: List<String>,
    ): List<AppEntryId> {
        val personalFirst = entries.personalFirst()
        val used = mostUsed.mapNotNull { packageName ->
            personalFirst.firstOrNull { it.id.packageName == packageName && !it.isSelf }?.id
        }
        return (essentials + used)
            .distinctBy { it.packageName to it.profileSerial }
            .take(WITH_MOST_USED_LIMIT)
    }

    private fun List<AppEntry>.personalFirst(): List<AppEntry> = sortedBy { it.profileKind != ProfileKind.Personal }
}

private fun List<AppEntry>.entryOf(app: DefaultApp): AppEntry? {
    val samePackage = filter { it.id.packageName == app.packageName }
    return samePackage.firstOrNull { it.id.activityName == app.activityName } ?: samePackage.firstOrNull()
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
