package dev.sebesta.dastlauncher.core.model

sealed interface NfcTapResult {
    data class Activate(val modeId: String) : NfcTapResult

    data object ReturnToAutomatic : NfcTapResult

    data class KeptManualPin(val modeId: String) : NfcTapResult

    data object UnknownTag : NfcTapResult
}

object ModeTriggers {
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

    fun minutesUntilNextBoundary(modes: List<LauncherMode>, day: Int, minute: Int): Int? {
        val edges = modes.schedules().flatMap { schedule ->
            schedule.days.flatMap { startDay ->
                val endDay = if (schedule.endMinute > schedule.startMinute) {
                    startDay
                } else {
                    nextDay(startDay)
                }
                listOf(startDay to schedule.startMinute, endDay to schedule.endMinute)
            }
        }
        return minutesUntilFirst(edges, day, minute)
    }

    fun minutesUntilNextStart(modes: List<LauncherMode>, day: Int, minute: Int): Int? = minutesUntilFirst(
        edges = modes.schedules().flatMap { schedule -> schedule.days.map { it to schedule.startMinute } },
        day = day,
        minute = minute,
    )

    private fun List<LauncherMode>.schedules(): List<ModeSchedule> =
        take(LauncherMode.MAX_MODES).mapNotNull { it.schedule }

    private fun minutesUntilFirst(edges: List<Pair<Int, Int>>, day: Int, minute: Int): Int? {
        if (edges.isEmpty() || day !in ModeSchedule.MONDAY..ModeSchedule.SUNDAY) return null
        if (minute !in 0 until ModeSchedule.MINUTES_PER_DAY) return null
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

fun overlayFavourites(userFavourites: List<ModeEntry>, mode: LauncherMode?): List<ModeEntry> =
    mode?.sanitised()?.favourites.orEmpty().ifEmpty { userFavourites }

fun overlayHiddenExtra(userHidden: List<ModeEntry>, mode: LauncherMode?): List<ModeEntry> {
    val extra = mode?.sanitised()?.hidden.orEmpty()
    return extra.filterNot { it in userHidden }
}

object ModeEditorRules {
    fun canAddMode(modeCount: Int): Boolean = modeCount < LauncherMode.MAX_MODES

    fun isSaveableName(name: String): Boolean =
        name.trim().isNotEmpty() && name.trim().length <= LauncherMode.MAX_NAME_LENGTH

    fun showNameCounter(name: String): Boolean = name.length >= LauncherMode.MAX_NAME_LENGTH - COUNTER_MARGIN

    fun deleteNeedsConfirmation(mode: LauncherMode, activeModeId: String?): Boolean =
        mode.id == activeModeId || mode.schedule != null || mode.nfcTagId != null

    fun overrideAfterDelete(manualModeId: String?, deletedModeId: String): String? =
        manualModeId?.takeIf { it != deletedModeId }

    private const val COUNTER_MARGIN: Int = 8
}

enum class ScheduleDaysKind { EveryDay, Weekdays, Weekend, Custom }

data class ModeSummaryTokens(
    val daysKind: ScheduleDaysKind?,
    val customDays: List<Int>,
    val startMinute: Int?,
    val endMinute: Int?,
    val overnight: Boolean,
    val hasNfcTag: Boolean,
    val followsDoNotDisturb: Boolean,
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
        followsDoNotDisturb = followsDoNotDisturb,
        isActive = active.mode?.id == id,
        activation = if (active.mode?.id == id) active.activation else ModeActivation.None,
    )
}
