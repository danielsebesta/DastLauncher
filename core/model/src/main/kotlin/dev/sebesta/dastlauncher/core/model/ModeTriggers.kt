package dev.sebesta.dastlauncher.core.model

/*
 * Trigger and apply decisions for launcher modes, pure so every rule is
 * unit-tested without Android: what an NFC tap does, when the next schedule
 * boundary falls (the one inexact alarm), how a mode overlays home without
 * rewriting the user's rows, and the editor rules the settings UI shares.
 *
 * Defaults applied (Daniel can change each; see the wiring README D1-D13):
 * D5 lossless overlay, D6 folder/shortcut rows stay, D7 undo commits on
 * mode-id change only, D8 NFC foreground-only and a second tap returns to
 * automatic, D10 a manual pin lasts until Automatic is chosen and beats
 * schedule and NFC, D13 one inexact minute-level boundary alarm.
 *
 * Privacy: nothing here can name a Private Space entry. Overlay inputs are
 * the user's own rows (already filtered by their owners) and a sanitised
 * mode; a private entry in a mode list is dropped again here, fail-closed,
 * so even a caller that forgot sanitised() cannot surface one.
 */

/** What one foreground NFC tap should do. The tag id itself is never logged or stored by this decision. */
sealed interface NfcTapResult {
    /** Activate [modeId] as [ModeActivation.Nfc] until the next boundary, manual change or second tap. */
    data class Activate(val modeId: String) : NfcTapResult

    /** The tapped tag's mode is already NFC-active: return to automatic (schedule may still apply). */
    data object ReturnToAutomatic : NfcTapResult

    /** A manual pin is in force (D10): the tap changes nothing; the summary already explains the pin. */
    data class KeptManualPin(val modeId: String) : NfcTapResult

    /** No mode is bound to this tag: one quiet message, nothing stored. */
    data object UnknownTag : NfcTapResult
}

object ModeTriggers {
    /**
     * Decides a tap. [nfcActiveModeId] is the mode currently active through
     * NFC, if any; a schedule-active mode tapped via its own tag becomes
     * NFC-active (so the second tap can still toggle it off), it does not
     * toggle off a mode the schedule turned on.
     */
    fun onNfcTap(
        modes: List<LauncherMode>,
        manualModeId: String?,
        nfcActiveModeId: String?,
        tappedTagId: String,
    ): NfcTapResult {
        val usable = modes.take(LauncherMode.MAX_MODES)
        val bound = usable.firstOrNull { it.nfcTagId != null && it.nfcTagId == tappedTagId }
            ?: return NfcTapResult.UnknownTag
        val pinned = usable.firstOrNull { it.id == manualModeId }
        return when {
            pinned != null -> NfcTapResult.KeptManualPin(pinned.id)
            bound.id == nfcActiveModeId -> NfcTapResult.ReturnToAutomatic
            else -> NfcTapResult.Activate(bound.id)
        }
    }

    /**
     * Minutes from ([day], [minute]) until the next schedule edge of any
     * mode, in 1..7*1440, or null when no mode is scheduled. The Android
     * layer arms one inexact alarm that far out and re-evaluates then; it
     * never polls. An edge exactly now is not "next": the caller has just
     * evaluated now, so the alarm is for the following edge.
     */
    fun minutesUntilNextBoundary(modes: List<LauncherMode>, day: Int, minute: Int): Int? {
        if (day !in ModeSchedule.MONDAY..ModeSchedule.SUNDAY) return null
        if (minute !in 0 until ModeSchedule.MINUTES_PER_DAY) return null
        val edges = modes.take(LauncherMode.MAX_MODES).mapNotNull { it.schedule }.flatMap { schedule ->
            schedule.days.flatMap { startDay ->
                val endDay = if (schedule.endMinute > schedule.startMinute) {
                    startDay
                } else {
                    nextDay(startDay)
                }
                listOf(startDay to schedule.startMinute, endDay to schedule.endMinute)
            }
        }
        if (edges.isEmpty()) return null
        val now = (day - 1) * ModeSchedule.MINUTES_PER_DAY + minute
        val week = 7 * ModeSchedule.MINUTES_PER_DAY
        return edges.minOf { (edgeDay, edgeMinute) ->
            val at = (edgeDay - 1) * ModeSchedule.MINUTES_PER_DAY + edgeMinute
            val delta = (at - now + week) % week
            if (delta == 0) week else delta
        }
    }

    private fun nextDay(day: Int): Int = if (day == ModeSchedule.SUNDAY) ModeSchedule.MONDAY else day + 1
}

/**
 * The lossless home overlay (D5/D6). [favourites] is what home renders in
 * the favourites block when [mode] is active: the mode's favourites in mode
 * order. Folder and shortcut rows are not mode entries and stay where they
 * are; the caller splices them back at their own positions. With no mode,
 * the user's own list is returned unchanged. The user's rows are never
 * rewritten, so mode-off restores exactly the previous home.
 */
fun overlayFavourites(userFavourites: List<ModeEntry>, mode: LauncherMode?): List<ModeEntry> =
    mode?.sanitised()?.favourites ?: userFavourites

/**
 * Hidden under a mode is additive: user-hidden OR mode-hidden, never an
 * unhide. Returns the extra entries the mode hides beyond the user's own.
 */
fun overlayHiddenExtra(userHidden: List<ModeEntry>, mode: LauncherMode?): List<ModeEntry> {
    val extra = mode?.sanitised()?.hidden.orEmpty()
    return extra.filterNot { it in userHidden }
}

/** Editor and list rules shared by settings UI and tests, so the UI cannot drift from the model caps. */
object ModeEditorRules {
    fun canAddMode(modeCount: Int): Boolean = modeCount < LauncherMode.MAX_MODES

    /** A name the editor may save: non-blank after trim, within the model cap. */
    fun isSaveableName(name: String): Boolean =
        name.trim().isNotEmpty() && name.trim().length <= LauncherMode.MAX_NAME_LENGTH

    /** Show the character counter only near the limit, per the design. */
    fun showNameCounter(name: String): Boolean = name.length >= LauncherMode.MAX_NAME_LENGTH - COUNTER_MARGIN

    /**
     * Confirmation is asked only when deleting changes home or drops a
     * trigger: the mode is active, scheduled or tag-bound. Deleting an
     * inert mode needs none.
     */
    fun deleteNeedsConfirmation(mode: LauncherMode, activeModeId: String?): Boolean =
        mode.id == activeModeId || mode.schedule != null || mode.nfcTagId != null

    /**
     * The manual override after [deletedModeId] is deleted: deleting the
     * pinned mode returns to automatic, any other pin is untouched.
     */
    fun overrideAfterDelete(manualModeId: String?, deletedModeId: String): String? =
        manualModeId?.takeIf { it != deletedModeId }

    private const val COUNTER_MARGIN: Int = 8
}

/** How a schedule reads in a summary line, as tokens the UI localises; no English is baked in here. */
enum class ScheduleDaysKind { EveryDay, Weekdays, Weekend, Custom }

data class ModeSummaryTokens(
    val daysKind: ScheduleDaysKind?,
    val customDays: List<Int>,
    val startMinute: Int?,
    val endMinute: Int?,
    /** End at or before start: the window ends the next morning and the UI must say so. */
    val overnight: Boolean,
    val hasNfcTag: Boolean,
    val isActive: Boolean,
    val activation: ModeActivation,
)

fun LauncherMode.summaryTokens(active: ActiveMode): ModeSummaryTokens {
    val schedule = schedule
    val days = schedule?.days.orEmpty()
    val kind = when {
        schedule == null -> null
        days.size == 7 -> ScheduleDaysKind.EveryDay
        days == setOf(1, 2, 3, 4, 5) -> ScheduleDaysKind.Weekdays
        days == setOf(6, 7) -> ScheduleDaysKind.Weekend
        else -> ScheduleDaysKind.Custom
    }
    return ModeSummaryTokens(
        daysKind = kind,
        customDays = if (kind == ScheduleDaysKind.Custom) days.sorted() else emptyList(),
        startMinute = schedule?.startMinute,
        endMinute = schedule?.endMinute,
        overnight = schedule != null && schedule.endMinute <= schedule.startMinute,
        hasNfcTag = nfcTagId != null,
        isActive = active.mode?.id == id,
        activation = if (active.mode?.id == id) active.activation else ModeActivation.None,
    )
}
