package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow

/**
 * How often each app was launched from DastLauncher, as a score that decays exponentially: one launch adds 1, and
 * the score halves every half-life (7 days by default). Groundwork for suggested favourites (parity H5) and for
 * sorting inside a letter by usage (parity L6); callers read the flows, nothing here draws anything.
 *
 * Nothing about Private Space apps is ever recorded, and DastLauncher's own entry is refused too, so settings never
 * tops the suggestions. Records are kept on the device only, are not exported, and [clear] wipes them all.
 */
interface LaunchHistory {
    /** The [n] highest-scored apps, highest first. Scores are decayed to the moment of collection. */
    fun topApps(n: Int): Flow<List<LaunchHistoryEntry>>

    /**
     * Every recorded app, highest first, decayed like [topApps]. Home reads this to rank suggestions and to score
     * every entry inside a letter, where limiting to a top few would starve the filter of candidates.
     */
    fun ranked(): Flow<List<LaunchHistoryEntry>> = topApps(Int.MAX_VALUE)

    /** The app's decayed score (0 when nothing is recorded), decayed to the moment of collection. */
    fun scoreOf(app: AppKey): Flow<Double>

    /**
     * Records one launch of [app]. Returns false and writes nothing when [app] is private, blank, or
     * DastLauncher's own entry.
     */
    suspend fun recordLaunch(app: AppKey): Boolean

    /** Forgets one app entry, for example because it was uninstalled. */
    suspend fun forgetApp(app: AppKey)

    /** Forgets every entry of [packageName] in [profile], for example after an uninstall in that profile. */
    suspend fun forgetPackage(packageName: String, profile: ProfileKind)

    /** Forgets every recorded app that is not in [present], for example after a snapshot that no longer lists it. */
    suspend fun pruneTo(present: List<AppKey>)

    /** Deletes every record ("Clear launch history"). */
    suspend fun clear()
}
