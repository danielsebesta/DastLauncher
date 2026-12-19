@file:Suppress("TooManyFunctions")

package dev.sebesta.dastlauncher.feature.home.modes

import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.overlayFavourites
import dev.sebesta.dastlauncher.core.model.overlayHiddenExtra

fun AppEntry.toModeEntryOrNull(): ModeEntry? =
    if (profileKind == ProfileKind.Private) {
        null
    } else {
        ModeEntry(
            packageName = id.packageName,
            activityName = id.activityName,
            profileKind = if (profileKind == ProfileKind.Clone) ProfileKind.Work else profileKind,
        )
    }

fun AppEntry.matchesModeEntry(modeEntry: ModeEntry): Boolean {
    if (profileKind == ProfileKind.Private || modeEntry.profileKind == ProfileKind.Private) return false
    if (id.packageName != modeEntry.packageName || id.activityName != modeEntry.activityName) return false
    return when (modeEntry.profileKind) {
        ProfileKind.Personal -> profileKind == ProfileKind.Personal

        ProfileKind.Work, ProfileKind.Clone ->
            profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

        ProfileKind.Private -> false
    }
}

fun resolveModeEntries(entries: List<AppEntry>, wanted: List<ModeEntry>): List<AppEntry> {
    val visible = entries.filter { it.profileKind != ProfileKind.Private }
    val resolved = LinkedHashMap<Any, AppEntry>()
    wanted.forEach { modeEntry ->
        val exact = visible.firstOrNull { it.matchesModeEntry(modeEntry) }
        val entry = exact ?: renamedEntryOf(visible, modeEntry)
        if (entry != null) resolved.putIfAbsent(entry.id, entry)
    }
    return resolved.values.toList()
}

private fun renamedEntryOf(entries: List<AppEntry>, modeEntry: ModeEntry): AppEntry? {
    if (modeEntry.profileKind == ProfileKind.Private) return null
    val samePackage = entries.filter { entry ->
        entry.id.packageName == modeEntry.packageName &&
            entry.matchesProfileKind(modeEntry.profileKind)
    }
    return samePackage.singleOrNull()
}

private fun AppEntry.matchesProfileKind(kind: ProfileKind): Boolean = when (kind) {
    ProfileKind.Personal -> profileKind == ProfileKind.Personal

    ProfileKind.Work, ProfileKind.Clone ->
        profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

    ProfileKind.Private -> false
}

fun modeFavouriteEntries(
    entries: List<AppEntry>,
    userFavouriteApps: List<AppEntry>,
    mode: LauncherMode?,
): List<AppEntry> {
    if (mode == null) return userFavouriteApps
    val userEntries = userFavouriteApps.mapNotNull { it.toModeEntryOrNull() }
    return resolveModeEntries(entries, overlayFavourites(userEntries, mode))
}

fun modeHiddenExtra(entries: List<AppEntry>, mode: LauncherMode?): List<ModeEntry> {
    if (mode == null) return emptyList()
    val userHidden = entries
        .filter { it.hiddenLevel != HiddenLevel.Shown }
        .mapNotNull { it.toModeEntryOrNull() }
    return overlayHiddenExtra(userHidden, mode)
}

fun List<AppEntry>.withoutModeHidden(extra: List<ModeEntry>): List<AppEntry> =
    if (extra.isEmpty()) {
        this
    } else {
        filterNot { entry -> extra.any { entry.matchesModeEntry(it) } }
    }

fun <T> spliceModeFavourites(
    userRows: List<T>,
    modeAppRows: List<T>,
    isAppRow: (T) -> Boolean,
): List<T> {
    val result = mutableListOf<T>()
    var nextModeApp = 0
    var lastFilledSlotEnd = -1
    userRows.forEach { row ->
        if (isAppRow(row)) {
            if (nextModeApp < modeAppRows.size) {
                result += modeAppRows[nextModeApp]
                nextModeApp++
                lastFilledSlotEnd = result.size
            }
        } else {
            result += row
        }
    }
    val extras = modeAppRows.drop(nextModeApp)
    if (extras.isNotEmpty()) {
        val at = if (lastFilledSlotEnd >= 0) lastFilledSlotEnd else 0
        result.addAll(at, extras)
    }
    return result
}

class ModeAnnouncementTracker {
    private var baselineSeen = false
    private var lastAnnouncedModeId: String? = null
    private var pending: ActiveMode? = null

    fun onApplied(active: ActiveMode, foreground: Boolean): ActiveMode? {
        if (!baselineSeen) {
            baselineSeen = true
            lastAnnouncedModeId = active.mode?.id
            return null
        }
        if (active.mode?.id == lastAnnouncedModeId) {
            pending = null
            return null
        }
        return if (foreground) {
            lastAnnouncedModeId = active.mode?.id
            pending = null
            active
        } else {
            pending = active
            null
        }
    }

    fun onForeground(): ActiveMode? {
        val waiting = pending ?: return null
        pending = null
        if (waiting.mode?.id == lastAnnouncedModeId) return null
        lastAnnouncedModeId = waiting.mode?.id
        return waiting
    }
}

fun selectedSwitcherModeId(modes: List<LauncherMode>, manualModeId: String?): String? =
    manualModeId?.takeIf { id -> modes.any { it.id == id } }

fun modeChangeForgetsReturnPosition(previous: ActiveMode?, next: ActiveMode): Boolean =
    previous != null && previous.mode?.id != next.mode?.id

const val MODE_HELD_TAG_WINDOW_MS: Long = 1_500L

fun isHeldModeTagRediscovery(
    lastTagId: String?,
    lastTagAtMs: Long,
    tagId: String,
    nowMs: Long,
): Boolean = tagId == lastTagId && nowMs - lastTagAtMs in 0 until MODE_HELD_TAG_WINDOW_MS
