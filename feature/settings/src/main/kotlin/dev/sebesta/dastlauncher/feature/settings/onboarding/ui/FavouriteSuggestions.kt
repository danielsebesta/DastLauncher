package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * What the favourites picker ticks before the user does anything (onboarding spec rule 7).
 *
 * One suggestion per job — phone, messages, camera, browser — at most [LIMIT]. The system default for the job
 * ([defaultPackages], in the same order) wins when the phone has it; otherwise the well-known packages for that
 * job are tried. Only apps the phone actually has are suggested: a row the user cannot open would be a promise
 * the launcher cannot keep. The personal app wins over a work one of the same package.
 */
internal object FavouriteSuggestions {
    /** Four suggestions fit above the fold at 200 % font scale; more would read as a decision already made. */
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

/** The apps a picker row can stand for: everything the user can launch today. Private Space is never here. */
internal fun AppIndex.pickableApps(): List<AppEntry> = entries.filter { !it.isSuspended && !it.isArchived }

/**
 * Fallback packages per job, used only when the system named no default. Package names are facts about the
 * platform; no label, icon or string comes from another launcher.
 */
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
