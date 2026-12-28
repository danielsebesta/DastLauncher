package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceOverride
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherUnit

sealed interface GlanceEvent {
    data object ClockTapped : GlanceEvent

    data object DateTapped : GlanceEvent

    data object SlotTapped : GlanceEvent

    data object EventTapped : GlanceEvent

    data object BatteryTapped : GlanceEvent

    data object BluetoothTapped : GlanceEvent

    data object WeatherTapped : GlanceEvent

    data object DoNotDisturbTapped : GlanceEvent

    data object MediaVisibilityToggled : GlanceEvent

    data object HeaderLongPressed : GlanceEvent

    data object MenuDismissed : GlanceEvent

    data class NextEventChanged(val enabled: Boolean) : GlanceEvent

    data class BatteryPercentageChanged(val enabled: Boolean) : GlanceEvent

    data class ClockStyleChanged(val style: GlanceClockStyle) : GlanceEvent

    data class DotMatrixOptionsChanged(val options: DotMatrixClockOptions) : GlanceEvent

    data class CalendarPermissionAnswered(val granted: Boolean) : GlanceEvent

    data object Resumed : GlanceEvent

    data object Stopped : GlanceEvent

    data class BluetoothEnabledChanged(val enabled: Boolean) : GlanceEvent

    data object BluetoothSheetOpened : GlanceEvent

    data object BluetoothSheetClosed : GlanceEvent

    data class BluetoothDevicePinned(val address: String?) : GlanceEvent

    data class BluetoothOverrideSaved(
        val address: String,
        val override: BluetoothDeviceOverride,
    ) : GlanceEvent

    data object BluetoothAccessRequested : GlanceEvent

    data class BluetoothPermissionAnswered(
        val granted: Boolean,
        val canAskAgain: Boolean = true,
        val dialogShown: Boolean = true,
    ) : GlanceEvent

    data object StepsTapped : GlanceEvent

    data class StepsEnabledChanged(val enabled: Boolean) : GlanceEvent

    data class StepsPermissionAnswered(val granted: Boolean, val dialogShown: Boolean = true) : GlanceEvent

    data class WeatherEnabledChanged(val enabled: Boolean) : GlanceEvent

    data class WeatherProviderChanged(val packageName: String?) : GlanceEvent

    data class WeatherTokenChanged(val token: String?) : GlanceEvent

    data class WeatherUnitChanged(val unit: WeatherUnit) : GlanceEvent
}
