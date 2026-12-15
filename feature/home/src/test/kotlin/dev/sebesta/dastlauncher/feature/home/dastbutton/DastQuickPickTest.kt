package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DastQuickPickTest {
    private val app = PreviewData.apps.first()
    private val openApp = DastButtonAction.OpenApp(
        GestureAction.OpenApp(app.id.packageName, app.id.activityName, BoundAppProfile.Personal),
    )

    @Test
    fun theTapListsTheDeviceChoicesWithoutNothingAndMarksTheTapInUse() {
        val state = DastButtonState(tap = DastButtonAction.Camera, choices = DastButtonAction.Fixed)

        val pick = state.quickPick(DastButtonSlot.Tap)

        assertEquals(DastButtonSlot.Tap, pick.slot)
        assertEquals(DastButtonAction.Fixed, pick.choices)
        assertEquals(DastButtonAction.Camera, pick.current)
        assertFalse(DastButtonAction.Nothing in pick.choices)
    }

    @Test
    fun theSwipeUpAlsoOffersNothingLastAndMarksTheSwipeInUse() {
        val state = DastButtonState(swipeUp = DastButtonAction.Nothing, choices = DastButtonAction.Fixed)

        val pick = state.quickPick(DastButtonSlot.SwipeUp)

        assertEquals(DastButtonAction.Fixed + DastButtonAction.Nothing, pick.choices)
        assertEquals(DastButtonAction.Nothing, pick.current)
    }

    @Test
    fun anActionTheDeviceCannotRunIsOfferedToNeitherSlot() {
        val choices = DastButtonAction.Fixed - DastButtonAction.Flashlight
        val state = DastButtonState(choices = choices)

        assertFalse(DastButtonAction.Flashlight in state.quickPick(DastButtonSlot.Tap).choices)
        assertFalse(DastButtonAction.Flashlight in state.quickPick(DastButtonSlot.SwipeUp).choices)
    }

    @Test
    fun theAppsOfBothSlotsAreListedAndNamedForTheirRows() {
        val state = DastButtonState(
            tap = openApp,
            tapApp = app,
            choices = DastButtonAction.Fixed + openApp,
        )

        assertEquals(openApp, state.quickPick(DastButtonSlot.Tap).choices.last())
        assertEquals(app, state.appNamedBy(openApp))
        assertNull(state.appNamedBy(DastButtonAction.Search))
    }

    @Test
    fun aPickIsStoredInItsSlotAndLeavesTheOtherAlone() {
        val settings = DastButtonSettings(tap = DastButtonAction.Search, swipeUp = DastButtonAction.Camera)

        assertEquals(
            DastButtonSettings(tap = DastButtonAction.Flashlight, swipeUp = DastButtonAction.Camera),
            settings.picked(DastButtonSlot.Tap, DastButtonAction.Flashlight),
        )
        assertEquals(
            DastButtonSettings(tap = DastButtonAction.Search, swipeUp = DastButtonAction.Nothing),
            settings.picked(DastButtonSlot.SwipeUp, DastButtonAction.Nothing),
        )
    }

    @Test
    fun aTapThatDoesNothingIsRefused() {
        val settings = DastButtonSettings()

        assertNull(settings.picked(DastButtonSlot.Tap, DastButtonAction.Nothing))
        assertTrue(settings.picked(DastButtonSlot.SwipeUp, DastButtonAction.Nothing) != null)
    }
}
