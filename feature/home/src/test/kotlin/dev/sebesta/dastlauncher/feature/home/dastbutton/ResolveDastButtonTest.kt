package dev.sebesta.dastlauncher.feature.home.dastbutton

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResolveDastButtonTest {
    private val entries = PreviewData.apps
    private val installed = entries.first()
    private val installedApp = DastButtonAction.OpenApp(
        GestureAction.OpenApp(installed.id.packageName, installed.id.activityName, BoundAppProfile.Personal),
    )
    private val goneApp = DastButtonAction.OpenApp(
        GestureAction.OpenApp("com.example.gone", "com.example.gone.Main", BoundAppProfile.Personal),
    )

    private fun resolve(
        settings: DastButtonSettings,
        missing: Set<DastButtonAction> = emptySet(),
        torch: TorchState = TorchState(),
    ) = resolveDastButton(settings, DastButtonCapabilities(missing), torch, entries)

    @Test
    fun theButtonTurnedOffIsNotDrawn() {
        assertNull(resolve(DastButtonSettings(enabled = false)))
    }

    @Test
    fun theDastLogoFollowsTheSettingAndKeepsTheTapAction() {
        assertFalse(resolve(DastButtonSettings())!!.showLogo)

        val state = resolve(DastButtonSettings(tap = DastButtonAction.Calendar, useLogo = true))!!

        assertTrue(state.showLogo)
        assertEquals(DastButtonAction.Calendar, state.tap)
    }

    @Test
    fun theDefaultsAreSearchAndCamera() {
        val state = resolve(DastButtonSettings())!!

        assertEquals(DastButtonAction.Search, state.tap)
        assertEquals(DastButtonAction.Camera, state.swipeUp)
    }

    @Test
    fun aFlashlightOnADeviceWithoutAFlashUnitFallsBackToSearch() {
        val state = resolve(
            DastButtonSettings(tap = DastButtonAction.Flashlight, swipeUp = DastButtonAction.Flashlight),
            missing = setOf(DastButtonAction.Flashlight),
        )!!

        assertEquals(DastButtonAction.Search, state.tap)
        assertEquals(DastButtonAction.Nothing, state.swipeUp)
        assertFalse(DastButtonAction.Flashlight in state.choices)
    }

    @Test
    fun aBusyTorchIsKeptAndItsStateShows() {
        val state = resolve(
            DastButtonSettings(tap = DastButtonAction.Flashlight),
            torch = TorchState(available = false, on = false),
        )!!

        assertEquals(DastButtonAction.Flashlight, state.tap)
        assertFalse(state.torchOn)

        val lit = resolve(DastButtonSettings(tap = DastButtonAction.Flashlight), torch = TorchState(true, on = true))!!
        assertTrue(lit.torchOn)
    }

    @Test
    fun lockWithoutTheServiceFallsBackToSearchAndLeavesTheChooser() {
        val state = resolve(
            DastButtonSettings(tap = DastButtonAction.LockScreen),
            missing = setOf(DastButtonAction.LockScreen),
        )!!

        assertEquals(DastButtonAction.Search, state.tap)
        assertFalse(DastButtonAction.LockScreen in state.choices)
    }

    @Test
    fun aSystemAppNoAppAnswersFallsBack() {
        val state = resolve(
            DastButtonSettings(tap = DastButtonAction.Calculator, swipeUp = DastButtonAction.Alarms),
            missing = setOf(DastButtonAction.Calculator, DastButtonAction.Alarms),
        )!!

        assertEquals(DastButtonAction.Search, state.tap)
        assertEquals(DastButtonAction.Nothing, state.swipeUp)
    }

    @Test
    fun anInstalledAppIsRunAndDrawnWithItsEntry() {
        val state = resolve(DastButtonSettings(tap = installedApp, swipeUp = installedApp))!!

        assertEquals(installedApp, state.tap)
        assertEquals(installed, state.tapApp)
        assertEquals(installed, state.swipeApp)
        assertEquals(installedApp, state.choices.last())
    }

    @Test
    fun anUninstalledAppFallsBack() {
        val state = resolve(DastButtonSettings(tap = goneApp, swipeUp = goneApp))!!

        assertEquals(DastButtonAction.Search, state.tap)
        assertEquals(DastButtonAction.Nothing, state.swipeUp)
        assertNull(state.tapApp)
    }
}
