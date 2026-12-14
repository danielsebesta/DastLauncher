package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BoundGestureDispatchTest {
    @Test
    fun everyHomeGestureActionMapsToItsMatchingEvent() {
        val openApp = GestureAction.OpenApp("preview.maps", "Main", BoundAppProfile.Personal)
        val expected = mapOf(
            GestureAction.Nothing to null,
            GestureAction.OpenAppSheet to null,
            GestureAction.OpenAppInfo to null,
            GestureAction.OpenSearch to HomeEvent.OpenSearchRequested,
            GestureAction.OpenAppList to HomeEvent.OpenAppListRequested,
            GestureAction.OpenWidgetPage to HomeEvent.AddWidgetRequested,
            GestureAction.OpenHomeMenu to HomeEvent.HomeMenuRequested,
            GestureAction.NotificationShade to HomeEvent.NotificationShadeRequested,
            GestureAction.QuickSettings to HomeEvent.QuickSettingsRequested,
            GestureAction.LockScreen to HomeEvent.LockScreenRequested,
            GestureAction.OpenSettings to HomeEvent.OpenSettingsRequested,
            openApp to HomeEvent.BoundAppRequested(openApp),
        )

        for ((action, event) in expected) {
            assertEquals(action.toString(), event, action.toHomeEvent())
        }
    }

    @Test
    fun findBoundAppMatchesPackageActivityAndProfile() {
        val maps = PreviewData.apps.first { it.label == "Maps" }
        val teams = PreviewData.apps.first { it.label == "Teams" }

        assertEquals(
            maps,
            findBoundApp(
                PreviewData.apps,
                GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Personal),
            ),
        )
        assertEquals(
            teams,
            findBoundApp(
                PreviewData.apps,
                GestureAction.OpenApp(teams.id.packageName, teams.id.activityName, BoundAppProfile.Work),
            ),
        )
        assertNull(
            findBoundApp(
                PreviewData.apps,
                GestureAction.OpenApp(maps.id.packageName, maps.id.activityName, BoundAppProfile.Work),
            ),
        )
        assertNull(
            findBoundApp(
                PreviewData.apps,
                GestureAction.OpenApp("missing.pkg", "Main", BoundAppProfile.Personal),
            ),
        )
    }
}
