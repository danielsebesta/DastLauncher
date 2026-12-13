package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** A launch history the test seeds directly; only the reads home makes are faithful. */
internal class FakeLaunchHistory : LaunchHistory {
    val entries = MutableStateFlow<List<LaunchHistoryEntry>>(emptyList())

    override fun topApps(n: Int): Flow<List<LaunchHistoryEntry>> =
        entries.map { rows -> rows.sortedByDescending { it.score }.take(n.coerceAtLeast(0)) }

    override fun ranked(): Flow<List<LaunchHistoryEntry>> =
        entries.map { rows -> rows.sortedByDescending { it.score } }

    override fun scoreOf(app: AppKey): Flow<Double> =
        entries.map { rows -> rows.firstOrNull { it.key == app }?.score ?: 0.0 }

    override suspend fun recordLaunch(app: AppKey): Boolean {
        entries.value = entries.value.filterNot { it.key == app } +
            LaunchHistoryEntry(app, (entries.value.firstOrNull { it.key == app }?.score ?: 0.0) + 1, 0L)
        return true
    }

    override suspend fun forgetApp(app: AppKey) {
        entries.value = entries.value.filterNot { it.key == app }
    }

    override suspend fun forgetPackage(packageName: String, profile: ProfileKind) {
        entries.value = entries.value.filterNot { it.key.packageName == packageName && it.key.profile == profile }
    }

    override suspend fun pruneTo(present: List<AppKey>) {
        entries.value = entries.value.filter { it.key in present }
    }

    override suspend fun clear() {
        entries.value = emptyList()
    }
}
