package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.content.Context
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import dev.sebesta.dastlauncher.feature.glance.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class BluetoothGlanceUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

    private var hostView: View? = null

    private fun show(content: @Composable () -> Unit) {
        compose.setContent {
            val view = LocalView.current
            SideEffect { hostView = view }
            content()
        }
    }

    private fun device(
        name: String = "Headphones",
        icon: BluetoothDeviceIcon = BluetoothDeviceIcon.Headphones,
        battery: Int? = 80,
        pinned: Boolean = false,
    ) = BluetoothGlanceDevice(
        address = "AA:BB",
        displayName = name,
        icon = icon,
        batteryPercent = battery,
        alias = null,
        manualIcon = null,
        pinned = pinned,
    )

    private fun showRow(
        device: BluetoothGlanceDevice?,
        fontScale: Float = 1f,
        onClick: () -> Unit = {},
        onChoose: () -> Unit = {},
    ) {
        show {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = fontScale)) {
                DastLauncherTheme {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF20242A))) {
                        BluetoothGlanceRow(device = device, onClick = onClick, onChoose = onChoose, onLongClick = {})
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
    }

    private fun assertCaptureNonBlank() {
        awaitFirstFrame(
            waitForIdle = {
                compose.mainClock.advanceTimeByFrame()
                compose.waitForIdle()
            },
            capture = { compose.onRoot().captureToImage().asAndroidBitmap() },
            redraw = { compose.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        val pixels = compose.onRoot()
            .captureNodeImageWhenSettled { compose.mainClock.advanceTimeByFrame() }
            .asImageBitmap()
            .toPixelMap()
        val colours = mutableSetOf<Color>()
        var x = 0
        while (x < pixels.width) {
            var y = 0
            while (y < pixels.height) {
                colours.add(pixels[x, y])
                y += CAPTURE_STEP_PX
            }
            x += CAPTURE_STEP_PX
        }
        assertTrue("capture looks blank: $colours", colours.size > 1)
    }

    @Test
    fun rowReadsNameAndPercentAsOneTalkBackStop() {
        var clicks = 0
        showRow(device(), onClick = { clicks++ })

        compose.onNodeWithContentDescription("Headphones connected, battery at 80%")
            .assertIsDisplayed()
            .performClick()
        assertEquals(1, clicks)
        assertCaptureNonBlank()
    }

    @Test
    fun rowOpensBluetoothAndOffersThePickerAsATalkBackAction() {
        var chosen = 0
        showRow(device(), onChoose = { chosen++ })

        val node = compose.onNodeWithContentDescription("Headphones connected, battery at 80%").fetchSemanticsNode()
        assertEquals(
            context.getString(R.string.glance_action_open_bluetooth),
            node.config[SemanticsActions.OnClick].label,
        )
        val choose = node.config[SemanticsActions.CustomActions]
            .first { it.label == context.getString(R.string.glance_bluetooth_action_choose) }
        compose.runOnUiThread { choose.action() }
        assertEquals(1, chosen)
    }

    @Test
    fun rowIsAtLeastATouchTargetTall() {
        showRow(device())

        compose.onNodeWithContentDescription("Headphones connected, battery at 80%")
            .assertHeightIsAtLeast(Sizes.MinTouchTarget)
    }

    @Test
    fun unknownBatteryShowsNoPercent() {
        showRow(device(battery = null))

        compose.onNodeWithContentDescription("Headphones connected").assertIsDisplayed()
        compose.onNodeWithText("Headphones").assertIsDisplayed()
    }

    @Test
    fun rowSurvives200PercentFont() {
        showRow(device(name = "A very long headphone name"), fontScale = 2f)

        compose.onNodeWithContentDescription("A very long headphone name connected, battery at 80%")
            .assertIsDisplayed()
        assertCaptureNonBlank()
    }

    @Test
    fun pickerOffersEveryIconAndPinsTheTappedDevice() {
        val events = mutableListOf<BluetoothPickerEvent>()
        show {
            DastLauncherTheme {
                BluetoothDeviceSheetContent(
                    state = working(listOf(device(pinned = false))),
                    onEvent = { events += it },
                )
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)

        compose.onNodeWithText(context.getString(R.string.glance_bluetooth_automatic)).assertIsDisplayed()
        compose.onAllNodesWithText("Headphones").onFirst().performClick()
        assertEquals(listOf(BluetoothPickerEvent.Pinned("AA:BB")), events)
        edit("Headphones").performClick()

        for (label in listOf("Earbuds", "Headphones", "Watch", "Speaker", "Car", "Gamepad", "Bluetooth")) {
            val expectedCount = if (label == "Headphones") 2 else 1
            compose.onAllNodesWithText(label).assertCountEquals(expectedCount)
        }
        assertCaptureNonBlank()
    }

    private fun edit(name: String) =
        compose.onNodeWithContentDescription(context.getString(R.string.glance_bluetooth_edit_device, name))

    @Test
    fun thePencilOpensTheEditorWithoutChoosingTheDevice() {
        val events = showSheet(working(listOf(device(name = "MEDIA NAV", icon = BluetoothDeviceIcon.Car))))

        edit("MEDIA NAV").performClick()

        text(R.string.glance_bluetooth_edit_title).assertIsDisplayed()
        assertEquals(emptyList<BluetoothPickerEvent>(), events)
    }

    @Test
    fun aNewNameAndIconAreSavedForThatDevice() {
        val events = showSheet(working(listOf(device(name = "MEDIA NAV", icon = BluetoothDeviceIcon.Car))))
        edit("MEDIA NAV").performClick()

        compose.onNode(hasSetTextAction()).performTextInput("Dacia")
        text(R.string.glance_bluetooth_icon_speaker).performScrollTo().performClick()
        text(R.string.glance_bluetooth_save).performScrollTo().performClick()

        val saved = BluetoothDeviceOverride(alias = "Dacia", icon = BluetoothDeviceIcon.Speaker)
        assertEquals(listOf(BluetoothPickerEvent.OverrideSaved("AA:BB", saved)), events)
        text(R.string.glance_bluetooth_automatic).assertIsDisplayed()
    }

    @Test
    fun aDeviceThatDisconnectsKeepsItsDraftAndDoesNotReopenTheEditor() {
        val events = mutableListOf<BluetoothPickerEvent>()
        var state by mutableStateOf(working(listOf(device())))
        show { DastLauncherTheme { BluetoothDeviceSheetContent(state = state, onEvent = { events += it }) } }
        edit("Headphones").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Work")

        state = working(emptyList())
        text(R.string.glance_bluetooth_save).performScrollTo().performClick()
        state = working(listOf(device()))

        assertEquals(
            listOf(BluetoothPickerEvent.OverrideSaved("AA:BB", BluetoothDeviceOverride(alias = "Work"))),
            events,
        )
        text(R.string.glance_bluetooth_edit_title).assertDoesNotExist()
    }

    @Test
    fun cancelLeavesTheDeviceAsItWas() {
        val events = showSheet(working(listOf(device())))
        edit("Headphones").performClick()

        text(R.string.glance_schedule_cancel).performScrollTo().performClick()

        text(R.string.glance_bluetooth_automatic).assertIsDisplayed()
        assertEquals(emptyList<BluetoothPickerEvent>(), events)
    }

    private fun working(devices: List<BluetoothGlanceDevice>) = BluetoothSheetState(
        enabled = true,
        access = BluetoothAccess.Granted,
        adapterOn = true,
        devices = devices,
    )

    private fun showSheet(state: BluetoothSheetState): List<BluetoothPickerEvent> {
        val events = mutableListOf<BluetoothPickerEvent>()
        show { DastLauncherTheme { BluetoothDeviceSheetContent(state = state, onEvent = { events += it }) } }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
        return events
    }

    private fun text(id: Int) = compose.onNodeWithText(context.getString(id))

    @Test
    fun missingAccessIsNamedAndTappingItAsks() {
        val events = showSheet(BluetoothSheetState(enabled = true, access = BluetoothAccess.Missing))

        text(R.string.glance_bluetooth_access_missing).assertIsDisplayed().performClick()

        assertEquals(listOf(BluetoothPickerEvent.AccessRequested), events)
    }

    @Test
    fun blockedAccessPointsToTheAppInfo() {
        val events = showSheet(BluetoothSheetState(enabled = true, access = BluetoothAccess.Blocked))

        text(R.string.glance_bluetooth_access_blocked).assertIsDisplayed().performClick()

        assertEquals(listOf(BluetoothPickerEvent.AccessRequested), events)
    }

    @Test
    fun workingBluetoothNeedsNoStatusRows() {
        showSheet(working(emptyList()))

        text(R.string.glance_bluetooth_none_connected).assertIsDisplayed()
        text(R.string.glance_bluetooth_access).assertDoesNotExist()
        text(R.string.glance_bluetooth_radio).assertDoesNotExist()
    }

    @Test
    fun switchedOffBluetoothLeadsToItsSettings() {
        val events = showSheet(working(emptyList()).copy(adapterOn = false))

        text(R.string.glance_bluetooth_off).assertIsDisplayed()
        text(R.string.glance_bluetooth_radio).performClick()

        assertEquals(listOf(BluetoothPickerEvent.SettingsRequested), events)
    }

    @Test
    fun clearingTheNameAndChoosingAutomaticBringsTheDeviceBack() {
        val named = device().copy(alias = "Moje", manualIcon = BluetoothDeviceIcon.Keyboard)
        val events = showSheet(working(listOf(named)))
        edit("Headphones").performClick()

        text(R.string.glance_bluetooth_icon_keyboard).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.glance_bluetooth_clear)).performClick()
        text(R.string.glance_bluetooth_icon_automatic).performClick()
        text(R.string.glance_bluetooth_save).performScrollTo().performClick()

        assertEquals(listOf(BluetoothPickerEvent.OverrideSaved("AA:BB", BluetoothDeviceOverride(alias = ""))), events)
    }

    @Test
    fun aDeviceWithoutABatteryReportSaysSo() {
        showSheet(working(listOf(device(battery = null))))

        text(R.string.glance_bluetooth_battery_unknown).assertIsDisplayed()
    }

    private companion object {
        const val SETTLE_MS = 1_000L
        const val CAPTURE_STEP_PX = 16
    }
}
