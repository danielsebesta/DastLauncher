package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceOverride

/** What a tap or long-press on the header asks for, one per line it can land on (glance spec 2.2). */
sealed interface GlanceEvent {
    /** Runs the configured "Clock tap opens" action. */
    data object ClockTapped : GlanceEvent

    /** Runs the configured "Date tap opens" action. */
    data object DateTapped : GlanceEvent

    /** Opens whatever the adaptive slot shows: the next event, the alarm, or Settings > Battery. */
    data object SlotTapped : GlanceEvent

    /** Hides the media card when it shows, or shows it again when the user hid it from the header. */
    data object MediaVisibilityToggled : GlanceEvent

    /** Long-press on header text opens the glance / home menu sheet (glance spec rule 11). */
    data object HeaderLongPressed : GlanceEvent

    /** The glance / home menu sheet was dismissed. */
    data object MenuDismissed : GlanceEvent

    /** Calendar row in the menu sheet: persists [GlancePreferences.nextEvent]. */
    data class NextEventChanged(val enabled: Boolean) : GlanceEvent

    /**
     * Battery-percentage row in the menu sheet: on → [dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode.Always],
     * off → Smart (adaptive default).
     */
    data class BatteryPercentageChanged(val enabled: Boolean) : GlanceEvent

    data class ClockStyleChanged(val style: GlanceClockStyle) : GlanceEvent

    /** A dot-matrix control in the clock-style sheet: persists [GlancePreferences.dotMatrix]. */
    data class DotMatrixOptionsChanged(val options: DotMatrixClockOptions) : GlanceEvent

    /**
     * The system dialog that tapping the calendar prompt opened has closed. Granting it shows the next event;
     * denying it hides the prompt.
     */
    data class CalendarPermissionAnswered(val granted: Boolean) : GlanceEvent

    /** The header came back to the foreground, so the calendar permission is read again. */
    data object Resumed : GlanceEvent

    /** Bluetooth row in the menu sheet: persists the switch and asks for the permission when turning on. */
    data class BluetoothEnabledChanged(val enabled: Boolean) : GlanceEvent

    /** The Bluetooth line, or the menu's choose row, was tapped: open the device picker sheet. */
    data object BluetoothSheetOpened : GlanceEvent

    data object BluetoothSheetClosed : GlanceEvent

    /** Pin one connected device for the Bluetooth line, or null back to automatic choice. */
    data class BluetoothDevicePinned(val address: String?) : GlanceEvent

    /** Save the alias and manual icon for one device; an empty override clears both. */
    data class BluetoothOverrideSaved(
        val address: String,
        val override: BluetoothDeviceOverride,
    ) : GlanceEvent

    /** The system dialog for `BLUETOOTH_CONNECT` closed; granting it arms the receiver at once. */
    data class BluetoothPermissionAnswered(val granted: Boolean) : GlanceEvent
}
