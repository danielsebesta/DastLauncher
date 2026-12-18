package dev.sebesta.dastlauncher.data.library

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Test

class LaunchHistoryDefaultsTest {
    @Test
    fun `ranked defaults to an unbounded top apps`() {
        val history = RecordingLaunchHistory()
        history.ranked()
        assertEquals(listOf(Int.MAX_VALUE), history.requestedLimits)
    }

    @Test
    fun `the default half life is seven days`() {
        assertEquals(7L, LAUNCH_HISTORY_HALF_LIFE_DAYS)
    }

    private class RecordingLaunchHistory : LaunchHistory {
        val requestedLimits = mutableListOf<Int>()

        override fun topApps(n: Int): Flow<List<LaunchHistoryEntry>> {
            requestedLimits += n
            return flowOf(emptyList())
        }

        override fun scoreOf(app: AppKey): Flow<Double> = flowOf(0.0)

        override suspend fun recordLaunch(app: AppKey): Boolean = false

        override suspend fun forgetApp(app: AppKey) = Unit

        override suspend fun forgetPackage(packageName: String, profile: ProfileKind) = Unit

        override suspend fun pruneTo(present: List<AppKey>) = Unit

        override suspend fun clear() = Unit
    }
}
