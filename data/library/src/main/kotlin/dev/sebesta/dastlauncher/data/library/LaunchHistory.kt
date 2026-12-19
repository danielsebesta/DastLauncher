package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow

interface LaunchHistory {
    fun topApps(n: Int): Flow<List<LaunchHistoryEntry>>

    fun ranked(): Flow<List<LaunchHistoryEntry>> = topApps(Int.MAX_VALUE)

    fun scoreOf(app: AppKey): Flow<Double>

    suspend fun recordLaunch(app: AppKey): Boolean

    suspend fun forgetApp(app: AppKey)

    suspend fun forgetPackage(packageName: String, profile: ProfileKind)

    suspend fun pruneTo(present: List<AppKey>)

    suspend fun clear()
}
