package dev.sebesta.dastlauncher.core.model

enum class BluetoothDeviceIcon {
    Earbuds,
    Headphones,
    Speaker,
    Watch,
    Phone,
    Computer,
    Keyboard,
    Mouse,
    Gamepad,
    Car,
    Generic,
    ;

    companion object {
        val pickerOrder: List<BluetoothDeviceIcon> = listOf(Earbuds, Headphones, Watch, Speaker, Car, Gamepad, Generic)
    }
}

fun bluetoothIconFor(
    deviceClass: Int,
    majorClass: Int,
    name: String?,
    alias: String? = null,
): BluetoothDeviceIcon {
    val byClass = iconForClass(deviceClass, majorClass)
    if (byClass in ICONS_THE_CLASS_DECIDES) return byClass
    val names = listOf(alias, name)
    val byName = names.firstNotNullOfOrNull(::bluetoothIconFromName)
    val carRadio = byClass != BluetoothDeviceIcon.Speaker && names.any(::namesARadio)
    return byName ?: if (carRadio) BluetoothDeviceIcon.Car else byClass
}

private val ICONS_THE_CLASS_DECIDES = setOf(
    BluetoothDeviceIcon.Phone,
    BluetoothDeviceIcon.Computer,
    BluetoothDeviceIcon.Keyboard,
    BluetoothDeviceIcon.Mouse,
    BluetoothDeviceIcon.Gamepad,
)

private fun iconForClass(deviceClass: Int, majorClass: Int): BluetoothDeviceIcon =
    when (deviceClass) {
        DEVICE_AUDIO_VIDEO_HEADPHONES,
        DEVICE_AUDIO_VIDEO_WEARABLE_HEADSET,
        DEVICE_AUDIO_VIDEO_HANDSFREE,
        -> BluetoothDeviceIcon.Headphones

        DEVICE_AUDIO_VIDEO_LOUDSPEAKER,
        DEVICE_AUDIO_VIDEO_HIFI_AUDIO,
        DEVICE_AUDIO_VIDEO_PORTABLE_AUDIO,
        DEVICE_AUDIO_VIDEO_DISPLAY_AND_LOUDSPEAKER,
        -> BluetoothDeviceIcon.Speaker

        DEVICE_AUDIO_VIDEO_CAR_AUDIO -> BluetoothDeviceIcon.Car

        DEVICE_WEARABLE_WRIST_WATCH -> BluetoothDeviceIcon.Watch

        DEVICE_PERIPHERAL_KEYBOARD,
        DEVICE_PERIPHERAL_KEYBOARD_POINTING,
        -> BluetoothDeviceIcon.Keyboard

        DEVICE_PERIPHERAL_POINTING -> BluetoothDeviceIcon.Mouse

        DEVICE_TOY_CONTROLLER,
        DEVICE_TOY_GAME,
        DEVICE_AUDIO_VIDEO_GAMING_TOY,
        -> BluetoothDeviceIcon.Gamepad

        else -> iconForMajorClass(majorClass)
    }

private fun iconForMajorClass(majorClass: Int): BluetoothDeviceIcon =
    when (majorClass) {
        MAJOR_PHONE -> BluetoothDeviceIcon.Phone
        MAJOR_COMPUTER -> BluetoothDeviceIcon.Computer
        MAJOR_WEARABLE -> BluetoothDeviceIcon.Watch
        MAJOR_AUDIO_VIDEO -> BluetoothDeviceIcon.Headphones
        else -> BluetoothDeviceIcon.Generic
    }

private const val DEVICE_AUDIO_VIDEO_WEARABLE_HEADSET = 1028
private const val DEVICE_AUDIO_VIDEO_HANDSFREE = 1032
private const val DEVICE_AUDIO_VIDEO_LOUDSPEAKER = 1044
private const val DEVICE_AUDIO_VIDEO_HEADPHONES = 1048
private const val DEVICE_AUDIO_VIDEO_PORTABLE_AUDIO = 1052
private const val DEVICE_AUDIO_VIDEO_CAR_AUDIO = 1056
private const val DEVICE_AUDIO_VIDEO_HIFI_AUDIO = 1064
private const val DEVICE_AUDIO_VIDEO_DISPLAY_AND_LOUDSPEAKER = 1084
private const val DEVICE_AUDIO_VIDEO_GAMING_TOY = 1096
private const val DEVICE_PERIPHERAL_KEYBOARD = 1344
private const val DEVICE_PERIPHERAL_POINTING = 1408
private const val DEVICE_PERIPHERAL_KEYBOARD_POINTING = 1472
private const val DEVICE_WEARABLE_WRIST_WATCH = 1796
private const val DEVICE_TOY_CONTROLLER = 2064
private const val DEVICE_TOY_GAME = 2068

private const val MAJOR_COMPUTER = 256
private const val MAJOR_PHONE = 512
private const val MAJOR_AUDIO_VIDEO = 1024
private const val MAJOR_WEARABLE = 1792

fun bluetoothDisplayName(
    alias: String?,
    deviceName: String?,
    maxLength: Int = 18,
): String? {
    val chosen = alias?.trim()?.takeIf { it.isNotEmpty() } ?: deviceName?.trim()?.takeIf { it.isNotEmpty() }
    val name = chosen ?: return null
    if (name.length <= maxLength) return name
    return name.take((maxLength - 1).coerceAtLeast(1)).trimEnd() + "…"
}

fun bluetoothBatteryPercent(reported: Int): Int? = reported.takeIf { it in 0..MAX_BATTERY_PERCENT }

private const val MAX_BATTERY_PERCENT = 100
