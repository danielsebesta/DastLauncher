package dev.sebesta.dastlauncher.feature.home.returning

import dev.sebesta.dastlauncher.data.usage.ResumedApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchReturnPolicyTest {
    private var elapsed = 1_000_000L
    private var wall = 1_700_000_000_000L
    private var resumed: List<String>? = null
    private var asked: Pair<Long, Long>? = null

    private val policy = LaunchReturnPolicy(
        resumedApps = ResumedApps { from, to ->
            asked = from to to
            resumed
        },
        elapsedClock = { elapsed },
        wallClock = { wall },
    )

    private fun pass(millis: Long) {
        elapsed += millis
        wall += millis
    }

    @Test
    fun backFromTheAppListWithinTheWindowKeepsThePlace() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(RETURN_WINDOW_MILLIS - 1)

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    @Test
    fun backFromAFolderWithinTheWindowKeepsThePlace() {
        policy.onLaunched(MAPS, LaunchSurface.Folder)
        pass(2_000)

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    @Test
    fun backAfterTheWindowGoesHome() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(RETURN_WINDOW_MILLIS + 1)

        assertEquals(ReturnDecision.Home, policy.onReturned())
    }

    @Test
    fun theWindowFollowsTheElapsedClockNotTheWallClock() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        elapsed += 1_000
        wall -= 3_600_000

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    @Test
    fun anotherAppSeenInBetweenGoesHome() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(3_000)
        resumed = listOf(MAPS, "com.example.chat", MAPS)

        assertEquals(ReturnDecision.Home, policy.onReturned())
    }

    @Test
    fun usageEventsAreAskedForTheTimeSinceTheLaunch() {
        val launchedAt = wall
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(3_000)

        policy.onReturned()

        assertEquals(launchedAt to wall, asked)
    }

    @Test
    fun onlyTheLaunchedAppAndPassingSystemScreensKeepThePlace() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(3_000)
        resumed = listOf(MAPS, "com.android.systemui", "com.google.android.permissioncontroller", MAPS)

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    @Test
    fun withoutUsageAccessOnlyTheWindowDecides() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(3_000)
        resumed = null

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    @Test
    fun aLaunchFromSearchAlwaysGoesHome() {
        policy.onLaunched(MAPS, LaunchSurface.Search)
        pass(500)

        assertFalse(policy.keepsPlaceWhileAway)
        assertEquals(ReturnDecision.Home, policy.onReturned())
    }

    @Test
    fun aLaunchFromHomeAtRestGoesHome() {
        policy.onLaunched(MAPS, LaunchSurface.Home)

        assertEquals(ReturnDecision.Home, policy.onReturned())
    }

    @Test
    fun theHomeButtonGoesHomeWhateverTheTimeAndForgetsTheLaunch() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        pass(100)

        assertEquals(ReturnDecision.Home, policy.onHomePressed())
        assertNull(policy.onReturned())
    }

    @Test
    fun turningTheScreenOffGoesHomeAndForgetsTheLaunch() {
        policy.onLaunched(MAPS, LaunchSurface.Folder)

        assertEquals(ReturnDecision.Home, policy.onScreenOff())
        assertFalse(policy.keepsPlaceWhileAway)
        assertNull(policy.onReturned())
    }

    @Test
    fun theLaunchIsForgottenAfterTheFirstReturn() {
        policy.onLaunched(MAPS, LaunchSurface.AppList)
        assertTrue(policy.keepsPlaceWhileAway)

        policy.onReturned()

        assertFalse(policy.keepsPlaceWhileAway)
        assertNull(policy.onReturned())
    }

    @Test
    fun nothingToDecideWithoutALaunch() {
        assertNull(policy.onReturned())
    }

    @Test
    fun aShortcutWithoutAKnownPackageIsDecidedByTheWindowAlone() {
        policy.onLaunched(packageName = null, surface = LaunchSurface.AppList)
        pass(3_000)
        resumed = listOf("com.example.chat")

        assertEquals(ReturnDecision.KeepPlace, policy.onReturned())
    }

    private companion object {
        const val MAPS = "com.example.maps"
    }
}
