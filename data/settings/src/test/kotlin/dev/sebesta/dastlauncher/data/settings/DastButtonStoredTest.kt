package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import org.junit.Assert.assertEquals
import org.junit.Test

/** How the Dast Button reads, including what it carries over from the two buttons it replaced (parity L7, X5). */
class DastButtonStoredTest {
    @Test
    fun anUntouchedInstallReadsTheDefaults() {
        assertEquals(DastButtonSettings(), mutablePreferencesOf().dastButton())
    }

    @Test
    fun theDastLogoStaysOffUntilItIsTurnedOn() {
        assertEquals(false, mutablePreferencesOf().dastButton().useLogo)
        assertEquals(
            true,
            mutablePreferencesOf(booleanPreferencesKey("dast_button_use_logo") to true).dastButton().useLogo,
        )
    }

    @Test
    fun theCornerQuickActionsSwitchOnBecomesTheQuickActionsTap() {
        val preferences = mutablePreferencesOf(booleanPreferencesKey("corner_action_enabled") to true)

        val button = preferences.dastButton()

        assertEquals(DastButtonAction.QuickActions, button.tap)
        assertEquals(DastButtonAction.Camera, button.swipeUp)
        assertEquals(true, button.enabled)
    }

    @Test
    fun theCornerQuickActionsSwitchOffKeepsSearch() {
        val preferences = mutablePreferencesOf(booleanPreferencesKey("corner_action_enabled") to false)

        assertEquals(DastButtonAction.Search, preferences.dastButton().tap)
    }

    @Test
    fun theSearchButtonsOwnStoredActionsCarryOver() {
        val preferences = mutablePreferencesOf(
            stringPreferencesKey("home_action_button_tap") to "Camera",
            stringPreferencesKey("home_action_button_swipe_up") to "Search",
        )

        val button = preferences.dastButton()

        assertEquals(DastButtonAction.Camera, button.tap)
        assertEquals(DastButtonAction.Search, button.swipeUp)
    }

    @Test
    fun aStoredDastButtonWinsOverTheLegacyValues() {
        val preferences = mutablePreferencesOf(
            booleanPreferencesKey("corner_action_enabled") to true,
            stringPreferencesKey("dast_button_tap") to "flashlight",
        )

        assertEquals(DastButtonAction.Flashlight, preferences.dastButton().tap)
    }

    @Test
    fun anUnknownOrDamagedValueFallsBackToTheDefault() {
        val preferences = mutablePreferencesOf(
            stringPreferencesKey("dast_button_tap") to "teleport",
            stringPreferencesKey("dast_button_swipe_up") to "open_app|only-a-package",
        )

        val button = preferences.dastButton()

        assertEquals(DastButtonAction.Search, button.tap)
        assertEquals(DastButtonAction.Camera, button.swipeUp)
    }

    @Test
    fun theTapNeverReadsAsNothing() {
        val preferences = mutablePreferencesOf(stringPreferencesKey("dast_button_tap") to "nothing")

        assertEquals(DastButtonAction.Search, preferences.dastButton().tap)
    }

    @Test
    fun everyActionRoundTripsThroughItsStoredName() {
        val app = DastButtonAction.OpenApp(GestureAction.OpenApp("p", "p.Main", BoundAppProfile.Personal))
        val shortcut = DastButtonAction.Shortcut(
            GestureAction.OpenApp("b", "b.Main", BoundAppProfile.Work),
            "new|private tab",
        )
        val all = DastButtonAction.Fixed + DastButtonAction.Nothing + app + shortcut

        all.forEach { action ->
            assertEquals(action, DastButtonActionCodec.decode(DastButtonActionCodec.encode(action), app))
        }
    }

    @Test
    fun aShortcutWithoutItsIdFallsBack() {
        val preferences = mutablePreferencesOf(stringPreferencesKey("dast_button_tap") to "shortcut|b|b.Main|Work|")

        assertEquals(DastButtonAction.Search, preferences.dastButton().tap)
    }
}
