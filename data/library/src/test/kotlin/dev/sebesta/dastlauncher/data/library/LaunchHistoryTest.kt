package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class LaunchHistoryTest {
    private var now = 0L

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `the score halves every half life`() = runHistory {
        val mail = app("org.mail")
        repeat(4) { assertTrue(recordLaunch(mail)) }

        assertEquals(4.0, scoreOf(mail), DELTA)
        now += HALF_LIFE_MILLIS
        assertEquals(2.0, scoreOf(mail), DELTA)
        now += HALF_LIFE_MILLIS
        assertEquals(1.0, scoreOf(mail), DELTA)
        now += HALF_LIFE_MILLIS * 2
        assertEquals(0.25, scoreOf(mail), DELTA)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `a new launch adds one to the decayed score and moves the last launch time`() = runHistory {
        val mail = app("org.mail")
        assertTrue(recordLaunch(mail))
        now += HALF_LIFE_MILLIS
        assertTrue(recordLaunch(mail))

        assertEquals(1.5, scoreOf(mail), DELTA)
        val entry = topApps(10).first().single()
        assertEquals(mail, entry.key)
        assertEquals(HALF_LIFE_MILLIS, entry.lastLaunchedMillis)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `private own and blank apps are never recorded`() = runHistory {
        val kept = app("org.mail")
        val secret = app("org.secret", ProfileKind.Private)
        val own = AppKey(OWN_PACKAGE, "dev.sebesta.dastlauncher.Main", ProfileKind.Personal)
        val blank = AppKey("", "Main", ProfileKind.Personal)

        assertTrue(recordLaunch(kept))
        assertFalse(recordLaunch(secret))
        assertFalse(recordLaunch(own))
        assertFalse(recordLaunch(blank))
        repeat(5) { assertFalse(recordLaunch(secret)) }

        assertEquals(0.0, scoreOf(secret), DELTA)
        assertEquals(listOf(kept), topApps(10).first().map { it.key })
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `top apps are highest first and limited to n`() = runHistory {
        val alpha = app("org.alpha")
        val beta = app("org.beta")
        val gamma = app("org.gamma")
        repeat(3) { recordLaunch(alpha) }
        recordLaunch(beta)
        now += HALF_LIFE_MILLIS
        recordLaunch(gamma)

        assertEquals(listOf(alpha, gamma, beta), topApps(10).first().map { it.key })
        assertEquals(listOf(alpha, gamma), topApps(2).first().map { it.key })
        assertEquals(emptyList<LaunchHistoryEntry>(), topApps(0).first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `equal scores fall back to the most recent launch`() = runHistory {
        val alpha = app("org.alpha")
        val beta = app("org.beta")
        recordLaunch(alpha)
        recordLaunch(alpha)
        now += HALF_LIFE_MILLIS
        recordLaunch(beta)

        val entries = topApps(10).first()
        assertEquals(beta, entries[0].key)
        assertEquals(1.0, entries[0].score, DELTA)
        assertEquals(alpha, entries[1].key)
        assertEquals(1.0, entries[1].score, DELTA)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `forgetting a package removes only that profile`() = runHistory {
        val personal = app("org.mail", ProfileKind.Personal)
        val work = app("org.mail", ProfileKind.Work)
        val other = app("org.other", ProfileKind.Personal)
        recordLaunch(personal)
        recordLaunch(work)
        recordLaunch(other)

        forgetPackage("org.mail", ProfileKind.Personal)
        assertEquals(0.0, scoreOf(personal), DELTA)
        assertEquals(1.0, scoreOf(work), DELTA)

        assertEquals(setOf(work, other), ranked().first().map { it.key }.toSet())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `prune to drops everything that is no longer present`() = runHistory {
        val kept = app("org.kept")
        val gone = app("org.gone")
        val alsoGone = app("org.also")
        recordLaunch(kept)
        recordLaunch(gone)
        recordLaunch(alsoGone)

        pruneTo(listOf(kept))

        assertEquals(listOf(kept), topApps(10).first().map { it.key })
        assertEquals(0.0, scoreOf(gone), DELTA)
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `clear wipes every record`() = runHistory {
        val mail = app("org.mail")
        recordLaunch(mail)
        clear()

        assertEquals(0.0, scoreOf(mail), DELTA)
        assertEquals(emptyList<LaunchHistoryEntry>(), topApps(10).first())
    }

    @Test(timeout = TEST_TIMEOUT_MILLIS)
    fun `history survives closing and reopening the database`() = runHistoryFile { history ->
        val mail = app("org.mail")
        assertTrue(history.recordLaunch(mail))
        assertTrue(history.recordLaunch(mail))
    }

    private fun runHistory(body: suspend LaunchHistory.() -> Unit) = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder<LaunchHistoryDatabase>(context)
            .setQueryCoroutineContext(Dispatchers.Unconfined)
            .build()
        try {
            val history: LaunchHistory = RoomLaunchHistory(database, OWN_PACKAGE, clock = { now })
            history.body()
        } finally {
            database.close()
        }
    }

    private fun runHistoryFile(open: suspend (LaunchHistory) -> Unit) = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = File(context.cacheDir, "launch-history-test.db")
        file.delete()
        try {
            val first = Room.databaseBuilder<LaunchHistoryDatabase>(context, file.absolutePath)
                .setQueryCoroutineContext(Dispatchers.Unconfined)
                .build()
            open(RoomLaunchHistory(first, OWN_PACKAGE, clock = { now }))
            first.close()

            val second = Room.databaseBuilder<LaunchHistoryDatabase>(context, file.absolutePath)
                .setQueryCoroutineContext(Dispatchers.Unconfined)
                .build()
            try {
                val reopened: LaunchHistory = RoomLaunchHistory(second, OWN_PACKAGE, clock = { now })
                assertEquals(2.0, reopened.scoreOf(app("org.mail")), DELTA)
            } finally {
                second.close()
            }
        } finally {
            file.delete()
        }
    }

    private suspend fun LaunchHistory.scoreOf(app: AppKey): Double =
        ranked().first().firstOrNull { it.key == app }?.score ?: 0.0

    private fun app(
        packageName: String,
        profile: ProfileKind = ProfileKind.Personal,
        activityClass: String = "$packageName.Main",
    ) = AppKey(packageName = packageName, activityClass = activityClass, profile = profile)

    private companion object {
        const val TEST_TIMEOUT_MILLIS = 20_000L
        const val OWN_PACKAGE = "dev.sebesta.dastlauncher"
        const val DAY_MILLIS = 86_400_000L
        const val HALF_LIFE_MILLIS = DAY_MILLIS * 7
        const val DELTA = 1e-9
    }
}
