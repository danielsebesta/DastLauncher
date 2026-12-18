package dev.sebesta.dastlauncher.core.model

/*
 * Weekly usage report (queue point 21a): screen time, most-used apps and
 * unlocks, aggregated locally from usage-stats-shaped inputs.
 *
 * Privacy contract, enforced by construction rather than by the UI:
 * - Opt-in, default off: [WeeklyUsageAggregator] returns
 *   [WeeklyUsageResult.Disabled] unless [WeeklyUsagePreferences.enabled].
 * - Private Space app names and packages never appear in the output. Private
 *   foreground time is folded into the total screen time only: no separate
 *   row, no app count, no launch count, so the report cannot attribute time
 *   to the Private Space or reveal what is inside it.
 * - Work (and clone) profiles are reported as their own sections, never
 *   merged into the personal top-apps list.
 * - Nothing here is serialisable and nothing may be written to backup or
 *   logs. The only backup-eligible value is the opt-in flag itself. Inputs
 *   must not be logged either; [DailyAppUsage.toString] redacts Private
 *   Space identity as a second line of defence.
 *
 * The Android layer (not in this patch) reads `UsageStatsManager` daily
 * buckets and keyguard-hidden unlock events and maps them into these inputs;
 * day boundaries come from the local time zone there, so DST-shortened or
 * lengthened days bucket correctly here.
 */

/** User opt-in for the weekly report. Default off; turning it off discards data. */
data class WeeklyUsagePreferences(
    val enabled: Boolean = false,
) {
    companion object {
        val Default = WeeklyUsagePreferences()
    }
}

/**
 * One app's foreground time on one day, as a daily usage-stats bucket gives
 * it. For [ProfileKind.Private] the caller should already pass blank
 * [packageName]/[label]; the aggregator ignores them either way.
 */
class DailyAppUsage(
    val dayStartEpochMs: Long,
    val packageName: String,
    val label: String?,
    val profile: ProfileKind,
    val foregroundMillis: Long,
    val launchCount: Int = 0,
) {
    override fun toString(): String =
        if (profile == ProfileKind.Private) {
            "DailyAppUsage(private, foregroundMillis=$foregroundMillis)"
        } else {
            "DailyAppUsage(packageName=$packageName, profile=$profile, " +
                "foregroundMillis=$foregroundMillis)"
        }
}

/**
 * Raw inputs for one report window. [dayStartsEpochMs] are the local-midnight
 * boundaries inside the window, ascending, first equal to [windowStartEpochMs];
 * typically 7 entries. [unlockEpochMs] are keyguard-dismissed timestamps.
 */
class WeeklyUsageInput(
    val windowStartEpochMs: Long,
    val windowEndEpochMs: Long,
    val dayStartsEpochMs: List<Long>,
    val samples: List<DailyAppUsage>,
    val unlockEpochMs: List<Long>,
    val hasUsageAccess: Boolean,
) {
    override fun toString(): String =
        "WeeklyUsageInput(days=${dayStartsEpochMs.size}, samples=${samples.size}, " +
            "unlocks=${unlockEpochMs.size}, hasUsageAccess=$hasUsageAccess)"
}

sealed interface WeeklyUsageResult {
    /** Opt-in is off: the caller must not even query usage stats. */
    data object Disabled : WeeklyUsageResult

    /** Opted in, but usage access was not granted in system settings. */
    data object NoUsageAccess : WeeklyUsageResult

    data class Ready(val report: WeeklyUsageReport) : WeeklyUsageResult
}

/** One app in a top-apps list. Never a Private Space app. */
data class TopAppUsage(
    val packageName: String,
    val label: String,
    val foregroundMillis: Long,
    val launchCount: Int,
    /** Share of the whole window's screen time, 0..1000 (tenths of a percent). */
    val sharePermille: Int,
)

/** Per-profile section. [kind] is Personal, Work or Clone, never Private. */
data class ProfileUsageSection(
    val kind: ProfileKind,
    val totalForegroundMillis: Long,
    val topApps: List<TopAppUsage>,
)

data class DayUsage(
    val dayStartEpochMs: Long,
    /** All profiles including unattributed Private Space time. */
    val foregroundMillis: Long,
    val unlockCount: Int,
)

data class WeeklyUsageReport(
    val windowStartEpochMs: Long,
    val windowEndEpochMs: Long,
    /** All profiles; Private Space time included but unattributed. */
    val totalForegroundMillis: Long,
    val averageDailyForegroundMillis: Long,
    val totalUnlocks: Int,
    val days: List<DayUsage>,
    /** Personal first, then Work, then Clone; empty sections omitted except Personal. */
    val sections: List<ProfileUsageSection>,
) {
    val isEmpty: Boolean
        get() = totalForegroundMillis == 0L && totalUnlocks == 0

    /** Index into [days] of the heaviest day, or null when there is no screen time. */
    val busiestDayIndex: Int?
        get() = days.indices
            .filter { days[it].foregroundMillis > 0L }
            .maxByOrNull { days[it].foregroundMillis }
}

object WeeklyUsageAggregator {
    const val DEFAULT_TOP_APPS: Int = 5
    const val MAX_TOP_APPS: Int = 20

    /** Bounds on untrusted-shaped input so aggregation work stays trivial. */
    const val MAX_SAMPLES: Int = 5_000
    const val MAX_UNLOCK_EVENTS: Int = 10_000
    const val MAX_LABEL_CHARS: Int = 80
    private const val PERMILLE: Long = 1000L

    fun aggregate(
        preferences: WeeklyUsagePreferences,
        input: WeeklyUsageInput,
        topAppsPerSection: Int = DEFAULT_TOP_APPS,
    ): WeeklyUsageResult {
        if (!preferences.enabled) return WeeklyUsageResult.Disabled
        if (!input.hasUsageAccess) return WeeklyUsageResult.NoUsageAccess

        val windowStart = input.windowStartEpochMs
        val windowEnd = maxOf(input.windowEndEpochMs, windowStart)
        val dayStarts = sanitiseDayStarts(input.dayStartsEpochMs, windowStart, windowEnd)
        val tally = tally(input, dayStarts, windowEnd)
        val unlocksPerDay = countUnlocks(input.unlockEpochMs, dayStarts, windowEnd)
        val sections = sectionsOf(tally, topAppsPerSection.coerceIn(1, MAX_TOP_APPS))

        return WeeklyUsageResult.Ready(
            WeeklyUsageReport(
                windowStartEpochMs = windowStart,
                windowEndEpochMs = windowEnd,
                totalForegroundMillis = tally.totalForeground,
                averageDailyForegroundMillis =
                if (dayStarts.isEmpty()) 0L else tally.totalForeground / dayStarts.size,
                totalUnlocks = unlocksPerDay.sum(),
                days = dayStarts.mapIndexed { index, start ->
                    DayUsage(start, tally.dayForeground[index], unlocksPerDay[index])
                },
                sections = sections,
            ),
        )
    }

    /** Running totals; Private Space counts toward the day and the total but never enters the app map. */
    private class Tally(dayCount: Int) {
        val dayForeground = LongArray(dayCount)
        val appTotals = LinkedHashMap<Pair<ProfileKind, String>, AppTotal>()
        val sectionTotals = mutableMapOf<ProfileKind, Long>()
        var totalForeground = 0L

        fun record(sample: DailyAppUsage, dayIndex: Int, clamped: Long) {
            if (sample.profile == ProfileKind.Private) {
                dayForeground[dayIndex] += clamped
                totalForeground += clamped
                return
            }
            val packageName = sample.packageName.trim()
            if (packageName.isEmpty()) return
            dayForeground[dayIndex] += clamped
            totalForeground += clamped
            sectionTotals[sample.profile] = (sectionTotals[sample.profile] ?: 0L) + clamped
            val total = appTotals.getOrPut(sample.profile to packageName) {
                AppTotal(sanitiseLabel(sample.label, packageName))
            }
            total.foregroundMillis += clamped
            total.launchCount += sample.launchCount.coerceAtLeast(0)
        }
    }

    private fun tally(input: WeeklyUsageInput, dayStarts: List<Long>, windowEnd: Long): Tally {
        val dayLengths = dayStarts.mapIndexed { index, start ->
            (dayStarts.getOrElse(index + 1) { windowEnd } - start).coerceAtLeast(0L)
        }
        val dayIndexByStart = dayStarts.withIndex().associate { (index, start) -> start to index }
        val tally = Tally(dayStarts.size)
        input.samples.take(MAX_SAMPLES).forEach { sample ->
            val dayIndex = dayIndexByStart[sample.dayStartEpochMs] ?: return@forEach
            // A single app cannot be in the foreground longer than the day.
            val clamped = minOf(sample.foregroundMillis, dayLengths[dayIndex])
            if (clamped > 0L) tally.record(sample, dayIndex, clamped)
        }
        return tally
    }

    private fun sectionsOf(tally: Tally, topLimit: Int): List<ProfileUsageSection> =
        listOf(ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone)
            .filter { kind -> kind == ProfileKind.Personal || (tally.sectionTotals[kind] ?: 0L) > 0L }
            .map { kind ->
                ProfileUsageSection(
                    kind = kind,
                    totalForegroundMillis = tally.sectionTotals[kind] ?: 0L,
                    topApps = tally.appTotals.entries
                        .filter { (key, _) -> key.first == kind }
                        .map { (key, total) ->
                            TopAppUsage(
                                packageName = key.second,
                                label = total.label,
                                foregroundMillis = total.foregroundMillis,
                                launchCount = total.launchCount,
                                sharePermille = sharePermille(total.foregroundMillis, tally.totalForeground),
                            )
                        }
                        .sortedWith(
                            compareByDescending<TopAppUsage> { it.foregroundMillis }
                                .thenBy { it.label.lowercase() }
                                .thenBy { it.packageName },
                        )
                        .take(topLimit),
                )
            }

    private class AppTotal(val label: String) {
        var foregroundMillis: Long = 0L
        var launchCount: Int = 0
    }

    private fun sanitiseDayStarts(raw: List<Long>, windowStart: Long, windowEnd: Long): List<Long> {
        if (windowEnd <= windowStart) return emptyList()
        val inside = raw.filter { it in windowStart until windowEnd }.distinct().sorted()
        return if (inside.firstOrNull() == windowStart) inside else listOf(windowStart) + inside
    }

    /** Exact duplicate timestamps are one unlock; events outside the window are dropped. */
    private fun countUnlocks(
        unlockEpochMs: List<Long>,
        dayStarts: List<Long>,
        windowEnd: Long,
    ): IntArray {
        val counts = IntArray(dayStarts.size)
        if (dayStarts.isEmpty()) return counts
        val unique = unlockEpochMs.take(MAX_UNLOCK_EVENTS).toHashSet()
        for (timestamp in unique) {
            if (timestamp < dayStarts.first() || timestamp >= windowEnd) continue
            var index = dayStarts.binarySearch(timestamp)
            if (index < 0) index = -index - 2
            if (index in counts.indices) counts[index]++
        }
        return counts
    }

    private fun sharePermille(part: Long, whole: Long): Int =
        if (whole <= 0L) 0 else ((part * PERMILLE) / whole).toInt().coerceIn(0, PERMILLE.toInt())

    /**
     * Labels are app-controlled text: strip control and bidi-override
     * characters, collapse whitespace, cap the length, fall back to the
     * package name when nothing readable remains.
     */
    private fun sanitiseLabel(raw: String?, packageName: String): String {
        val cleaned = raw
            ?.filterNot { it.isISOControl() || it in BIDI_OVERRIDES }
            ?.replace(WHITESPACE_RUN, " ")
            ?.trim()
            ?.take(MAX_LABEL_CHARS)
            ?.trim()
        return cleaned?.takeIf { it.isNotEmpty() } ?: packageName
    }

    private val WHITESPACE_RUN = Regex("\\s+")
    private val BIDI_OVERRIDES = setOf(
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
        '\u2066', '\u2067', '\u2068', '\u2069',
    )
}
