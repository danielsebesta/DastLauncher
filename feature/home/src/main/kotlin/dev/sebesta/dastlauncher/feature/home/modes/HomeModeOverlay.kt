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

/*
 * Applying the active mode to home, losslessly (D5/D6): the user's stored
 * rows are never rewritten. While a mode is active the favourites block
 * shows the mode's favourite apps in mode order, spliced into the app slots
 * of the user's block so folder and shortcut rows stay where they are; the
 * alphabetical list additionally hides the mode's hidden apps (user-hidden
 * OR mode-hidden, never an unhide). Mode off therefore restores exactly the
 * previous home, including edits made to the underlying rows meanwhile.
 *
 * Private Space fail-closed at every step: a private entry in a mode list
 * is dropped by sanitised() inside overlayFavourites/overlayHiddenExtra,
 * a private index entry never matches a mode entry, and a mode entry can
 * never name the private profile into the block or out of the list.
 */

/** The mode entry naming [this] app, or null for a Private Space entry, which a mode may never name. */
fun AppEntry.toModeEntryOrNull(): ModeEntry? =
    if (profileKind == ProfileKind.Private) {
        null
    } else {
        ModeEntry(
            packageName = id.packageName,
            activityName = id.activityName,
            // Clone is stored as Work everywhere else in the library; a mode
            // entry picked from a clone profile reads back as Work too.
            profileKind = if (profileKind == ProfileKind.Clone) ProfileKind.Work else profileKind,
        )
    }

/**
 * Whether [entry] is the app [modeEntry] names. Work and Clone are one
 * stored kind, so a Work mode entry matches either; Personal matches only
 * Personal; a Private entry matches nothing, whatever the mode says.
 */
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

/**
 * The index entries [wanted] names, in wanted order. An entry whose app is
 * gone is a tombstone and shows nothing, exactly like a stored favourite
 * row; an update that renamed a package's only launcher activity keeps its
 * row (app index rule 15), matched by package within the same profile kind.
 * Duplicates collapse to the first mention.
 */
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

/**
 * The mode's favourite apps as home rows' entries: [overlayFavourites] over
 * the user's own favourite apps, resolved against the index. With no mode
 * this is the user's favourites unchanged.
 */
fun modeFavouriteEntries(
    entries: List<AppEntry>,
    userFavouriteApps: List<AppEntry>,
    mode: LauncherMode?,
): List<AppEntry> {
    if (mode == null) return userFavouriteApps
    val userEntries = userFavouriteApps.mapNotNull { it.toModeEntryOrNull() }
    return resolveModeEntries(entries, overlayFavourites(userEntries, mode))
}

/**
 * The extra apps [mode] hides beyond the user's own hidden levels, as mode
 * entries. Additive only: nothing here can unhide a user-hidden app.
 */
fun modeHiddenExtra(entries: List<AppEntry>, mode: LauncherMode?): List<ModeEntry> {
    if (mode == null) return emptyList()
    val userHidden = entries
        .filter { it.hiddenLevel != HiddenLevel.Shown }
        .mapNotNull { it.toModeEntryOrNull() }
    return overlayHiddenExtra(userHidden, mode)
}

/** [this] list without the apps [extra] names; Private Space entries are never removed by a mode. */
fun List<AppEntry>.withoutModeHidden(extra: List<ModeEntry>): List<AppEntry> =
    if (extra.isEmpty()) {
        this
    } else {
        filterNot { entry -> extra.any { entry.matchesModeEntry(it) } }
    }

/**
 * Splices [modeAppRows] into the app slots of [userRows] (D6): folder and
 * shortcut rows keep their places, app slots fill in mode order, surplus
 * user app slots disappear, and mode apps beyond the slot count land right
 * after the last filled slot — or at the head of the block when the user
 * has no app slot at all, so the mode's favourites still lead and the
 * folders stay after them. With no mode the caller passes the user's own
 * app rows and gets [userRows] back unchanged in shape.
 */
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
            // A surplus user app slot is simply not shown while the mode is on.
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

/**
 * When a mode change is announced to TalkBack, exactly once. The mode home
 * starts in is the baseline and is not announced; a change in the
 * foreground announces at once; a change while home is hidden (schedule
 * boundary, NFC state settling) waits and announces on the next arrival
 * only if it still differs from what was last announced, so returning home
 * never replays a stale or already-heard mode. An activation-only change
 * (manual to schedule, same mode) moves no row and announces nothing.
 */
class ModeAnnouncementTracker {
    private var baselineSeen = false
    private var lastAnnouncedModeId: String? = null
    private var pending: ActiveMode? = null

    /** The mode just applied; returns what to announce now, or null. */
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

    /** Home arrived in the foreground; returns the waiting announcement, if it is still news. */
    fun onForeground(): ActiveMode? {
        val waiting = pending ?: return null
        pending = null
        if (waiting.mode?.id == lastAnnouncedModeId) return null
        lastAnnouncedModeId = waiting.mode?.id
        return waiting
    }
}

/**
 * Which switcher radio is selected: the manual pin, or Automatic (null)
 * when there is no pin or the pin names a mode that no longer exists. The
 * radio is the user's choice, not the schedule's; the active mode and why
 * it is active are said beside it, never by moving the radio.
 */
fun selectedSwitcherModeId(modes: List<LauncherMode>, manualModeId: String?): String? =
    manualModeId?.takeIf { id -> modes.any { it.id == id } }

/**
 * Whether resolving [next] after [previous] must forget a remembered return position (queue item 17):
 * only a real mode-id change, because the overlay then shows different rows and a remembered launch
 * position would restore into a list it never came from. The first resolve ([previous] null) forgets
 * nothing - home was still Loading, so no launch could be remembered yet - and an activation-only
 * change (same mode, new reason) moves no row, so the position stays valid. This is the same guard
 * the undo mirror uses; the coordinator itself lives with return-to-position and is called beside
 * `undoCoordinator.onModeChanged` when the two stacks meet.
 */
fun modeChangeForgetsReturnPosition(previous: ActiveMode?, next: ActiveMode): Boolean =
    previous != null && previous.mode?.id != next.mode?.id

/** Same-tag rediscovery inside this window is a held tag, not a second tap (mirrors the lifecycle machine). */
const val MODE_HELD_TAG_WINDOW_MS: Long = 1_500L

/**
 * Whether a tag discovery is the held-tag rediscovery the lifecycle machine ignores: the same tag
 * again inside [MODE_HELD_TAG_WINDOW_MS] of the accepted tap, on the monotonic clock. Home's snapshot
 * resolves the same tap the controller does, so it must ignore exactly the same rediscoveries or a
 * held tag would read as the second tap that returns to automatic (D8) on one side only. A different
 * tag inside the window is a real tap, and a clock reading before the last tap is never held.
 */
fun isHeldModeTagRediscovery(
    lastTagId: String?,
    lastTagAtMs: Long,
    tagId: String,
    nowMs: Long,
): Boolean = tagId == lastTagId && nowMs - lastTagAtMs in 0 until MODE_HELD_TAG_WINDOW_MS
