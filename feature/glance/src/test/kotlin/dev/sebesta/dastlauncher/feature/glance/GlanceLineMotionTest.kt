package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceRow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class GlanceLineMotionTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aNewBatteryPercentReplacesTheOldOneAtOnce() {
        showChange(battery(67), battery(68)) { Slot(it) }

        assertShown("67", times = 0)
        assertShown("68", times = 1)
    }

    @Test
    fun theMinutesBeforeAnEventCountDownInPlace() {
        showChange(event("in 14 minutes"), event("in 13 minutes")) { Slot(it) }

        assertShown("in 14", times = 0)
        assertShown("in 13", times = 1)
    }

    @Test
    fun anotherItemFadesInWhileTheOldOneFadesOut() {
        showChange(battery(67), GlanceSlot.Alarm("07:00")) { Slot(it) }

        assertShown("67", times = 1)
        assertShown("07:00", times = 1)

        compose.mainClock.autoAdvance = true
        assertShown("67", times = 0)
        assertShown("07:00", times = 1)
    }

    @Test
    fun theHeadphonePercentReplacesTheOldOneAtOnce() {
        showChange(headphones(80), headphones(79)) { device ->
            BluetoothGlanceRow(device, onClick = {}, onChoose = {}, onLongClick = {})
        }

        assertShown("80", times = 0)
        assertShown("79", times = 1)
    }

    private fun <T> showChange(from: T, to: T, line: @Composable (T) -> Unit) {
        var shown by mutableStateOf(from)
        compose.setContent { DastLauncherTheme(reducedMotion = false) { line(shown) } }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        shown = to
        Snapshot.sendApplyNotifications()
        repeat(FRAMES_INTO_THE_CHANGE) { compose.mainClock.advanceTimeByFrame() }
    }

    @Composable
    private fun Slot(slot: GlanceSlot) = GlanceSlotLine(slot, onClick = {}, onLongClick = {})

    private fun assertShown(text: String, times: Int) {
        val shown = hasText(text, substring = true) or hasContentDescription(text, substring = true)
        compose.onAllNodes(shown).assertCountEquals(times)
    }

    private fun battery(percent: Int) = GlanceSlot.Battery(percent, GlanceSlot.Battery.Kind.Charging)

    private fun event(time: String) =
        GlanceSlot.CalendarEvent("Lunch", timeText = time, beginMillis = 1, endMillis = 2, eventId = 3)

    private fun headphones(percent: Int) = BluetoothGlanceDevice(
        address = "AA:BB",
        displayName = "Headphones",
        icon = BluetoothDeviceIcon.Headphones,
        batteryPercent = percent,
        alias = null,
        manualIcon = null,
        pinned = false,
    )

    private companion object {
        const val FRAMES_INTO_THE_CHANGE = 2
    }
}
