package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Every Dast Button action goes through an existing home event; none has a dispatcher of its own. */
class DastButtonEventsTest {
    @Test
    fun eachActionMapsToTheHomeEventThatAlreadyRunsIt() {
        val expected = mapOf(
            DastButtonAction.Search to HomeEvent.OpenSearchRequested,
            DastButtonAction.Flashlight to HomeEvent.FlashlightRequested,
            DastButtonAction.Camera to HomeEvent.CameraRequested,
            DastButtonAction.NotificationSummary to HomeEvent.NotificationSummaryRequested,
            DastButtonAction.QuickActions to HomeEvent.CornerActionsRequested,
            DastButtonAction.LockScreen to HomeEvent.LockScreenRequested,
            DastButtonAction.NotificationShade to HomeEvent.NotificationShadeRequested,
            DastButtonAction.AddWidget to HomeEvent.AddWidgetRequested,
            DastButtonAction.OpenSettings to HomeEvent.OpenSettingsRequested,
            DastButtonAction.Calculator to HomeEvent.SystemAppRequested(DastButtonAction.Calculator),
            DastButtonAction.Alarms to HomeEvent.SystemAppRequested(DastButtonAction.Alarms),
            DastButtonAction.Calendar to HomeEvent.SystemAppRequested(DastButtonAction.Calendar),
            DastButtonAction.VoiceAssistant to HomeEvent.SystemAppRequested(DastButtonAction.VoiceAssistant),
        )

        assertEquals(DastButtonAction.Fixed.toSet(), expected.keys)
        expected.forEach { (action, event) -> assertEquals(event, action.toHomeEvent()) }
    }

    @Test
    fun anAppRunsAsTheBoundAppGestureDoes() {
        val target = GestureAction.OpenApp("com.example.notes", "com.example.notes.Main", BoundAppProfile.Work)

        assertEquals(HomeEvent.BoundAppRequested(target), DastButtonAction.OpenApp(target).toHomeEvent())
    }

    @Test
    fun nothingRunsNothing() {
        assertNull(DastButtonAction.Nothing.toHomeEvent())
    }
}
