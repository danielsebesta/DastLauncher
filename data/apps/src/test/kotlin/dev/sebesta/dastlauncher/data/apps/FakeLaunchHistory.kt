package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.data.library.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeLaunchHistory : LaunchHistory {
    val recorded = mutableListOf<AppKey>()
    val forgottenPackages = mutableListOf<Pair<String, ProfileKind>>()
    val prunedTo = mutableListOf<List<AppKey>>()
    private val state = MutableStateFlow<List<LaunchHistoryEntry>>(emptyList())

    override fun topApps(n: Int): Flow<List<LaunchHistoryEntry>> =
        state.map { it.sortedByDescending { entry -> entry.score }.take(n.coerceAtLeast(0)) }

    override fun scoreOf(app: AppKey): Flow<Double> =
        state.map { entries -> entries.firstOrNull { it.key == app }?.score ?: 0.0 }

    override suspend fun recordLaunch(app: AppKey): Boolean {
        recorded += app
        state.value = state.value.filterNot { it.key == app } +
            LaunchHistoryEntry(app, (state.value.firstOrNull { it.key == app }?.score ?: 0.0) + 1, 0L)
        return true
    }

    override suspend fun forgetApp(app: AppKey) {
        state.value = state.value.filterNot { it.key == app }
    }

    override suspend fun forgetPackage(packageName: String, profile: ProfileKind) {
        forgottenPackages += packageName to profile
        state.value = state.value.filterNot { it.key.packageName == packageName && it.key.profile == profile }
    }

    override suspend fun pruneTo(present: List<AppKey>) {
        prunedTo += present
        state.value = state.value.filter { it.key in present }
    }

    override suspend fun clear() {
        state.value = emptyList()
    }
}
