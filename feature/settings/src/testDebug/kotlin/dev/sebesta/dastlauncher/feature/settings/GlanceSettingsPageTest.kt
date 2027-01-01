package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothAccess
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothSheetState
import dev.sebesta.dastlauncher.feature.glance.steps.StepsState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Test

internal class GlanceSettingsPageTest : SettingsScreenTestBase() {
    @Test
    fun theStepsSwitchIsOfferedOnlyWithHealthConnect() {
        show(SettingsPreviewData.glance.withSteps(StepsState(available = true, on = false)))
        composeRule.onNodeWithText("Steps").performScrollTo()
        composeRule.onNodeWithText("Steps").performClick()

        assertEquals(listOf<SettingsEvent>(SettingsEvent.StepsChanged(on = true)), events)
    }

    @Test
    fun theCalendarAndBatterySwitchesReportTheirChange() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Calendar").performScrollTo().performClick()
        composeRule.onNodeWithText("Show battery percentage").performScrollTo().performClick()

        assertEquals(
            listOf(SettingsEvent.NextEventChanged(on = true), SettingsEvent.BatteryPercentageChanged(on = true)),
            events,
        )
    }

    @Test
    fun aPhoneWithoutHealthConnectHasNoStepsRowAndNoSearchResult() {
        val found = SettingsPreviewData.glance.copy(searchResults = listOf(SearchableSetting.Steps))
        show(found.withSteps(StepsState()))

        composeRule.onAllNodesWithText("Steps").assertCountEquals(0)
        assertEquals(emptyList<SearchableSetting>(), found.withSteps(StepsState()).searchResults)
        assertEquals(found.searchResults, found.withSteps(StepsState(available = true)).searchResults)
    }

    @Test
    fun theClockStyleRowOpensThePickerWithSamples() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock style").performScrollTo()
        composeRule.onNodeWithText("Clock style").performClick()

        assertEquals(SettingsEvent.ClockStyleRequested, events.single())
    }

    @Test
    fun theClockTapRowOffersTheGlanceActionsWithoutLockScreen() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()
        composeRule.onAllNodesWithText("Open search").onFirst().performClick()

        assertEquals(SettingsEvent.ClockTapActionSelected(GlanceTapAction.OpenSearch), events.single())
    }

    @Test
    fun theDateTapRowBindsLockScreenWhileTheServiceIsOn() {
        show(SettingsPreviewData.glance.copy(lockServiceEnabled = true))

        composeRule.onNodeWithText("Date tap opens").performScrollTo()
        composeRule.onNodeWithText("Date tap opens").performClick()
        composeRule.onAllNodesWithText("Lock screen").onFirst().performClick()

        assertEquals(SettingsEvent.DateTapActionSelected(GlanceTapAction.LockScreen), events.single())
    }

    @Test
    fun lockScreenWhileTheServiceIsOffIsTaggedPickedAndExplained() {
        show(SettingsPreviewData.glance)

        composeRule.onNodeWithText("Clock tap opens").performScrollTo()
        composeRule.onNodeWithText("Clock tap opens").performClick()
        composeRule.onNodeWithText("Needs Lock screen service").assertExists()
        composeRule.onAllNodesWithText("Lock screen").onFirst().performClick()
        composeRule.onNodeWithText("Allow DastLauncher to lock the screen?").assertExists()

        assertEquals(SettingsEvent.ClockTapActionSelected(GlanceTapAction.LockScreen), events.single())
    }

    @Test
    fun theBluetoothRowSaysWhichDeviceIsShown() {
        val headphones = BluetoothGlanceDevice(
            address = "00:11",
            displayName = "Headphones",
            icon = BluetoothDeviceIcon.Headphones,
            batteryPercent = null,
            alias = null,
            manualIcon = null,
            pinned = true,
        )
        val bluetooth = BluetoothSheetState(
            enabled = true,
            access = BluetoothAccess.Granted,
            devices = listOf(headphones),
            pinnedAddress = headphones.address,
        )
        composeRule.setContent {
            SettingsPreviewTheme {
                SettingsScreen(state = SettingsPreviewData.glance, onEvent = {}, bluetooth = bluetooth)
            }
        }

        composeRule.onNodeWithText("Headphones").performScrollTo()
        composeRule.onNodeWithText("Headphones").assertExists()
    }
}
