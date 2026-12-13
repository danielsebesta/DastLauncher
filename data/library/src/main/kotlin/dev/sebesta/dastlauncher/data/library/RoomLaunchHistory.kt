package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlin.math.pow

internal class RoomLaunchHistory(
    private val database: LaunchHistoryDatabase,
    private val ownPackageName: String,
    private val clock: () -> Long = System::currentTimeMillis,
    private val halfLifeMillis: Long = DEFAULT_HALF_LIFE_MILLIS,
) : LaunchHistory {
    override fun topApps(n: Int): Flow<List<LaunchHistoryEntry>> {
        if (n <= 0) return flowOf(emptyList())
        return ranked().map { it.take(n) }
    }

    override fun ranked(): Flow<List<LaunchHistoryEntry>> =
        database.launchHistoryDao().observe().map { rows ->
            val now = clock()
            rows.map { row -> row.toEntry().decayedTo(now) }.sortedWith(ENTRY_ORDER)
        }

    override fun scoreOf(app: AppKey): Flow<Double> {
        val identity = app.identity() ?: return flowOf(0.0)
        return database.launchHistoryDao().observe().map { rows ->
            val now = clock()
            rows.firstOrNull { it.identity == identity }?.toEntry()?.decayedTo(now)?.score ?: 0.0
        }
    }

    override suspend fun recordLaunch(app: AppKey): Boolean {
        // Private apps, blanks and DastLauncher's own entry are refused before anything is written.
        if (app.packageName == ownPackageName) return false
        val identity = app.identity() ?: return false
        val storedProfile = checkNotNull(app.profile.stored())
        val dao = database.launchHistoryDao()
        val now = clock()
        val previous = dao.find(identity)?.let { decayedScore(it.score, it.lastLaunchedMillis, now) } ?: 0.0
        dao.upsert(
            LaunchHistoryEntity(
                identity = identity,
                packageName = app.packageName,
                activityClass = app.activityClass,
                profile = storedProfile,
                score = previous + 1,
                lastLaunchedMillis = now,
            ),
        )
        return true
    }

    override suspend fun forgetApp(app: AppKey) {
        val identity = app.identity() ?: return
        database.launchHistoryDao().delete(identity)
    }

    override suspend fun forgetPackage(packageName: String, profile: ProfileKind) {
        val stored = profile.stored() ?: return
        database.launchHistoryDao().deletePackage(packageName, stored)
    }

    override suspend fun pruneTo(present: List<AppKey>) {
        val keep = present.mapNotNull { it.identity() }.toSet()
        val stale = database.launchHistoryDao().list()
            .filterNot { it.identity in keep }
            .map { it.identity }
        if (stale.isNotEmpty()) database.launchHistoryDao().deleteIdentities(stale)
    }

    override suspend fun clear() {
        database.launchHistoryDao().deleteAll()
    }

    private fun LaunchHistoryEntry.decayedTo(nowMillis: Long): LaunchHistoryEntry =
        copy(score = decayedScore(score, lastLaunchedMillis, nowMillis))

    private fun decayedScore(score: Double, fromMillis: Long, nowMillis: Long): Double {
        val elapsed = (nowMillis - fromMillis).coerceAtLeast(0L)
        return score * HALF.pow(elapsed.toDouble() / halfLifeMillis.toDouble())
    }

    private companion object {
        const val HALF = 0.5
        val ENTRY_ORDER = compareByDescending<LaunchHistoryEntry> { it.score }
            .thenByDescending { it.lastLaunchedMillis }
            .thenBy { it.key.packageName }
            .thenBy { it.key.activityClass }
            .thenBy { it.key.profile }
    }
}

/** The default half-life of a launch score: 7 days (parity H5/L6 groundwork). */
const val LAUNCH_HISTORY_HALF_LIFE_DAYS = 7L

private const val MILLIS_PER_DAY = 86_400_000L
private const val DEFAULT_HALF_LIFE_MILLIS = LAUNCH_HISTORY_HALF_LIFE_DAYS * MILLIS_PER_DAY
