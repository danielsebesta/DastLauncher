package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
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

/**
 * The Bluetooth glance line and the device picker as the user meets them: one TalkBack stop with the
 * percent, no percent when unknown, every picker icon offered, and captures asserted non-blank because
 * the golden PNGs are recorded with the Roborazzi record task, not carried in this snapshot.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class BluetoothGlanceUiTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context = ApplicationProvider.getApplicationContext()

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

    private fun showRow(device: BluetoothGlanceDevice?, fontScale: Float = 1f, onClick: () -> Unit = {}) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 2f, fontScale = fontScale)) {
                DastLauncherTheme {
                    Box(Modifier.fillMaxWidth().background(Color(0xFF20242A))) {
                        BluetoothGlanceRow(device = device, onClick = onClick, onLongClick = {})
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)
    }

    private fun assertCaptureNonBlank() {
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
        compose.setContent {
            DastLauncherTheme {
                BluetoothDeviceSheetContent(
                    devices = listOf(device(pinned = false)),
                    pinnedAddress = null,
                    permissionGranted = true,
                    onEvent = { events += it },
                )
            }
        }
        compose.mainClock.advanceTimeBy(SETTLE_MS)

        compose.onNodeWithText(context.getString(R.string.glance_bluetooth_automatic)).assertIsDisplayed()
        compose.onAllNodesWithText("Headphones").onFirst().performClick()
        assertEquals(listOf(BluetoothPickerEvent.Pinned("AA:BB")), events)

        // The editor opens for the tapped device with the whole picker, earbuds apart from headphones.
        for (label in listOf("Earbuds", "Headphones", "Headset", "Speaker", "Watch", "Smartwatch")) {
            val expectedCount = if (label == "Headphones") 2 else 1
            compose.onAllNodesWithText(label).assertCountEquals(expectedCount)
        }
        assertCaptureNonBlank()
    }

    @Test
    fun pickerExplainsMissingPermissionAndNoDevices() {
        compose.setContent {
            DastLauncherTheme {
                BluetoothDeviceSheetContent(
                    devices = emptyList(),
                    pinnedAddress = null,
                    permissionGranted = false,
                    onEvent = {},
                )
            }
        }
        compose.onNodeWithText(context.getString(R.string.glance_bluetooth_permission_needed))
            .assertIsDisplayed()
    }

    private companion object {
        const val SETTLE_MS = 1_000L
        const val CAPTURE_STEP_PX = 16
    }
}
