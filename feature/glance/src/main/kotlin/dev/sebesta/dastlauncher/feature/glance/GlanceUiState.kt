package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceDevice

/**
 * Everything the glance header shows at one moment (glance spec 2.1 and 2.3).
 *
 * @property clock the local time without seconds, in the device's 12- or 24-hour format.
 * @property date the date as the user's locale writes it.
 * @property slot the one contextual item that qualifies now, or null when none does and the line collapses.
 * @property doNotDisturbOn true while a restrictive interruption filter is on; the context line then carries a
 *   moon glyph beside the slot, or on its own when no slot qualifies.
 * @property calendarPermissionToAsk true once, when the prompt was tapped and the screen should ask for
 *   `READ_CALENDAR`; only the screen can show the system dialog.
 * @property mediaControlsAvailable true while a media session qualifies for the card, shown or hidden by the
 *   user from the header; the header's media toggle shows only then.
 * @property mediaControlsHidden true when the user hid the card from the header for the current track.
 */
@Immutable
data class GlanceUiState(
    val clock: String,
    val date: String,
    val slot: GlanceSlot? = null,
    val doNotDisturbOn: Boolean = false,
    val calendarPermissionToAsk: Boolean = false,
    val mediaControlsAvailable: Boolean = false,
    val mediaControlsHidden: Boolean = false,
    /** True while the glance / home menu sheet opened by a header long-press is showing. */
    val menuOpen: Boolean = false,
    val nextEvent: Boolean = false,
    val batteryPercentage: Boolean = false,
    /** The charge to write after the date, or null when the slot shows the battery or the user did not ask. */
    val batteryPercentOnDateLine: Int? = null,
    val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    /** How the dot-matrix style draws its dots; read by that style alone. */
    val dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    /** The numeric date for the dot matrix's date line, or empty when that line is off or another style shows. */
    val dateDots: String = "",
    /** What the clock tap runs; the header names it for TalkBack and the route decides who carries it out. */
    val clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    /** What the date tap runs; see [clockTapAction]. */
    val dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
    /** The connected Bluetooth device to show under the slot, or null when the row collapses. */
    val bluetoothDevice: BluetoothGlanceDevice? = null,
    /** Every connected device, for the picker sheet. */
    val bluetoothDevices: List<BluetoothGlanceDevice> = emptyList(),
    val bluetoothEnabled: Boolean = false,
    val bluetoothPinnedAddress: String? = null,
    val bluetoothPermissionGranted: Boolean = false,
    /** True once, when the row was turned on and the screen should ask for `BLUETOOTH_CONNECT`. */
    val bluetoothPermissionToAsk: Boolean = false,
    val bluetoothSheetOpen: Boolean = false,
) {
    val menu: GlanceHomeMenuState
        get() = GlanceHomeMenuState(
            nextEvent = nextEvent,
            batteryPercentage = batteryPercentage,
            clockStyle = clockStyle,
            dotMatrix = dotMatrix,
            clock = clock,
            mediaControlsAvailable = mediaControlsAvailable,
            mediaControlsHidden = mediaControlsHidden,
            bluetoothEnabled = bluetoothEnabled,
            bluetoothDevices = bluetoothDevices,
            bluetoothPinnedAddress = bluetoothPinnedAddress,
            bluetoothPermissionGranted = bluetoothPermissionGranted,
        )
}
