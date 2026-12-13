package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import org.junit.Assert.assertEquals
import org.junit.Test

class GestureActionCodecTest {
    @Test
    fun everyPayloadLessActionRoundTrips() {
        val actions = listOf(
            GestureAction.Nothing,
            GestureAction.OpenSearch,
            GestureAction.OpenAppList,
            GestureAction.OpenWidgetPage,
            GestureAction.OpenHomeMenu,
            GestureAction.NotificationShade,
            GestureAction.QuickSettings,
            GestureAction.LockScreen,
            GestureAction.OpenSettings,
            GestureAction.OpenAppSheet,
            GestureAction.OpenAppInfo,
        )

        actions.forEach { action ->
            assertEquals(action, GestureActionCodec.decode(GestureActionCodec.encode(action), GestureAction.Nothing))
        }
    }

    @Test
    fun anOpenAppBindingRoundTripsWithItsPayload() {
        val action = GestureAction.OpenApp("com.example.maps", "com.example.maps.Main", BoundAppProfile.Work)

        assertEquals(action, GestureActionCodec.decode(GestureActionCodec.encode(action), GestureAction.Nothing))
    }

    @Test
    fun legacyEnumNamesReadAsTheirSealedEquivalents() {
        assertEquals(GestureAction.OpenSearch, "OpenSearch".toBoundGesture(GestureAction.Nothing))
        assertEquals(GestureAction.LockScreen, "LockScreen".toBoundGesture(GestureAction.Nothing))
        assertEquals(GestureAction.OpenHomeMenu, "OpenHomeMenu".toBoundGesture(GestureAction.Nothing))
    }

    @Test
    fun legacyOpenAnAppWithoutAPayloadIsUnbound() {
        assertEquals(GestureAction.Nothing, "OpenAnApp".toBoundGesture(GestureAction.OpenSearch))
        assertEquals(GestureAction.Nothing, "open_an_app".toBoundGesture(GestureAction.OpenSearch))
    }

    @Test
    fun unknownBlankAndBrokenValuesFallBackToTheDefault() {
        assertEquals(GestureAction.OpenSearch, null.toBoundGesture(GestureAction.OpenSearch))
        assertEquals(GestureAction.OpenSearch, " ".toBoundGesture(GestureAction.OpenSearch))
        assertEquals(GestureAction.OpenSearch, "open_an_app_later".toBoundGesture(GestureAction.OpenSearch))
        assertEquals(
            GestureAction.OpenSearch,
            "open_app|com.example.maps".toBoundGesture(GestureAction.OpenSearch),
        )
    }
}
