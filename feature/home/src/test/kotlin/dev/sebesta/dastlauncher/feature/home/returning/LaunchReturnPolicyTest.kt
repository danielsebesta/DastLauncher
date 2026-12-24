package dev.sebesta.dastlauncher.feature.home.returning

import dev.sebesta.dastlauncher.data.usage.ResumedApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LaunchReturnPolicyTest {
    private var elapsed = 1_000_000L
    private var wall = 1_700_000_000_000L
    private var resumed: List<String>? = null
    private var asked: Pair<Long, Long>? = null
    private var iconsOf = emptySet<String>()

    private val policy = LaunchReturnPolicy(
        resumedApps = ResumedApps { from, to ->
            asked = from to to
            resumed
        },
        elapsedClock = { elapsed },
        wallClock = { wall },
        recentsPackage = { RECENTS },
    )

    private fun pass(millis: Long) {
        elapsed += millis
        wall += millis
    }

    private fun openMaps(from: ReturnLayer = ReturnLayer.AppList) {
        policy.onLaunched(LaunchedApp(MAPS, profileSerial = 0L, activityName = MAPS_MAIN), from)
        pass(300)
        policy.onLeft()
    }

    private fun homeFrom(packageName: String, activityName: String = "$packageName.Main", serial: Long = 0L) =
        policy.onHomeIntent(ClosingApp(packageName, activityName, serial)) { it.activityName in iconsOf }

    private fun homeWithoutAContract() = policy.onHomeIntent(closing = null) { false }

    @Test
    fun theHomeGestureReturnsToTheLayerTheAppWasOpenedFrom() {
        ReturnLayer.entries.forEach { layer ->
            openMaps(from = layer)
            pass(2_000)

            assertEquals(layer, homeFrom(MAPS, MAPS_MAIN))
            assertEquals(layer, policy.layer)
        }
    }

    @Test
    fun halfAMinuteOrAnHourInTheAppChangesNothing() {
        listOf(30_000L, 3_600_000L).forEach { stay ->
            openMaps()
            pass(stay)

            assertEquals(ReturnLayer.AppList, homeFrom(MAPS, MAPS_MAIN))
        }
    }

    @Test
    fun backAndTheHomeButtonReturnToTheListToo() {
        openMaps()
        pass(30_000)
        assertEquals(ReturnLayer.AppList, policy.onResumed())

        openMaps()
        pass(30_000)
        assertEquals(ReturnLayer.AppList, homeWithoutAContract())
    }

    @Test
    fun theHomeGestureFromAnotherAppGoesHome() {
        openMaps()
        pass(2_000)

        assertEquals(ReturnLayer.Home, homeFrom(CHAT))
        assertEquals(ReturnLayer.Home, policy.onResumed())
    }

    @Test
    fun theSameAppInAnotherProfileIsAnotherApp() {
        openMaps()

        assertEquals(ReturnLayer.Home, homeFrom(MAPS, MAPS_MAIN, serial = 10L))
    }

    @Test
    fun anotherIconOfTheSamePackageIsAnotherApp() {
        iconsOf = setOf("$MAPS.Timeline")
        openMaps()

        assertEquals(ReturnLayer.Home, homeFrom(MAPS, "$MAPS.Timeline"))
    }

    @Test
    fun aScreenWithoutAnIconBelongsToTheAppThatWasOpened() {
        openMaps()

        assertEquals(ReturnLayer.AppList, homeFrom(MAPS, "$MAPS.Navigation"))
    }

    @Test
    fun theDecisionIsMadeOnceAndResumingDoesNotChangeIt() {
        openMaps()
        homeFrom(MAPS, MAPS_MAIN)
        resumed = listOf(CHAT)

        assertEquals(ReturnLayer.AppList, policy.onResumed())
    }

    @Test
    fun theNextPressOfHomeGoesHome() {
        openMaps()
        homeFrom(MAPS, MAPS_MAIN)
        policy.onResumed()

        assertEquals(ReturnLayer.Home, homeWithoutAContract())
    }

    @Test
    fun aGlimpseOfHomeDuringTheBackGestureForgetsNothing() {
        openMaps()
        assertTrue(policy.onLeft())

        assertEquals(ReturnLayer.AppList, policy.onResumed())
    }

    @Test
    fun aLaterStopWithoutALaunchLeavesFromHome() {
        openMaps()
        policy.onResumed()

        assertFalse(policy.onLeft())
        assertEquals(ReturnLayer.Home, policy.onResumed())
    }

    @Test
    fun aLaunchThatNeverCoveredHomeIsForgottenByTheTimeOfALaterStop() {
        policy.onLaunched(LaunchedApp(MAPS, 0L, MAPS_MAIN), ReturnLayer.AppList)
        pass(LEAVING_MILLIS + 1)

        assertFalse(policy.isReturning)
        assertFalse(policy.onLeft())
    }

    @Test
    fun theHomeGestureWhileTheAppIsStillOpeningKeepsTheList() {
        policy.onLaunched(LaunchedApp(MAPS, 0L, MAPS_MAIN), ReturnLayer.AppList)
        pass(200)

        assertTrue(policy.isReturning)
        assertEquals(ReturnLayer.AppList, homeFrom(MAPS, MAPS_MAIN))
    }

    @Test
    fun turningTheScreenOffGoesHome() {
        openMaps()
        policy.forget()

        assertEquals(ReturnLayer.Home, homeFrom(MAPS, MAPS_MAIN))
    }

    @Test
    fun withUsageAccessTheAppSeenLastDecidesWhereNoContractNamesIt() {
        openMaps()
        resumed = listOf(MAPS, CHAT)
        assertEquals(ReturnLayer.Home, policy.onResumed())

        openMaps()
        resumed = listOf(MAPS, CHAT, RECENTS, MAPS, "com.android.systemui")
        assertEquals(ReturnLayer.AppList, policy.onResumed())
    }

    @Test
    fun theContractNeedsNoUsageEvents() {
        openMaps()

        homeFrom(MAPS, MAPS_MAIN)

        assertEquals(null, asked)
    }

    @Test
    fun aShortcutReturnsWithItsOwnerFromAnyOfItsScreens() {
        iconsOf = setOf(MAPS_MAIN)
        policy.onLaunched(LaunchedApp(MAPS, profileSerial = 0L), ReturnLayer.AppList)
        policy.onLeft()

        assertEquals(ReturnLayer.AppList, homeFrom(MAPS, MAPS_MAIN))
    }

    private companion object {
        const val MAPS = "com.example.maps"
        const val MAPS_MAIN = "com.example.maps.Main"
        const val CHAT = "com.example.chat"
        const val RECENTS = "com.example.recents"
    }
}
