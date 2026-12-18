package dev.sebesta.dastlauncher.core.model

/**
 * The icon a connected Bluetooth device gets in the glance (queue item 24). Pure model: the glyph itself is
 * drawn by the UI layer from Material Symbols, this enum only names which one. [pickerOrder] is every icon the
 * picker offers, in the order it shows them; a manual choice per device always wins over [bluetoothIconFor].
 */
enum class BluetoothDeviceIcon {
    Earbuds,
    Headphones,
    Headset,
    Speaker,
    Watch,
    Smartwatch,
    Phone,
    Computer,
    Keyboard,
    Mouse,
    Gamepad,
    Car,
    Generic,
    ;

    companion object {
        /** Every icon the picker offers (Daniel: all suitable ones, earbuds and headphones apart). */
        val pickerOrder: List<BluetoothDeviceIcon> = entries.toList()
    }
}

/**
 * Maps a Bluetooth device class to an icon. [deviceClass] is `BluetoothClass.deviceClass` and [majorClass] is
 * `BluetoothClass.majorDeviceClass`; the numeric values below are the public `BluetoothClass.Device` constants,
 * kept as literals so this module stays free of Android types. [name] is the device's advertised name and is
 * only a hint for the earbuds/headphones split, which the class alone cannot make: both report
 * AUDIO_VIDEO_HEADPHONES or AUDIO_VIDEO_WEARABLE_HEADSET. A name that says nothing keeps [BluetoothDeviceIcon.Headphones].
 */
fun bluetoothIconFor(
    deviceClass: Int,
    majorClass: Int,
    name: String?,
): BluetoothDeviceIcon =
    when (deviceClass) {
        DEVICE_AUDIO_VIDEO_HEADPHONES,
        DEVICE_AUDIO_VIDEO_WEARABLE_HEADSET,
        DEVICE_AUDIO_VIDEO_HANDSFREE,
        -> if (name.looksLikeEarbuds()) BluetoothDeviceIcon.Earbuds else BluetoothDeviceIcon.Headphones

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
        MAJOR_WEARABLE -> BluetoothDeviceIcon.Smartwatch
        MAJOR_AUDIO_VIDEO -> BluetoothDeviceIcon.Headphones
        else -> BluetoothDeviceIcon.Generic
    }

/**
 * True when the advertised name reads as true-wireless earbuds rather than over-ear headphones. Deliberately
 * narrow: a wrong Earbuds guess on big headphones is worse than the neutral Headphones default, and the picker
 * can always correct it per device.
 */
private fun String?.looksLikeEarbuds(): Boolean {
    val folded = this?.lowercase() ?: return false
    return EARBUD_NAME_HINTS.any { hint -> hint in folded }
}

private val EARBUD_NAME_HINTS =
    listOf(
        "earbuds",
        "ear bud",
        "airpods",
        "buds",
        "freebuds",
        "galaxy buds",
        "pixel buds",
        "nothing ear",
        "in-ear",
        "tws",
    )

// BluetoothClass.Device / Device.Major public constant values (verified against the Android SDK).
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

/**
 * What the glance shows for one connected device: the user's [alias] when set, otherwise the advertised
 * [deviceName] shortened to [maxLength] so a long vendor name cannot push the battery percent off the row.
 * The advertised name is personal data: callers keep it in memory only and never write it to a backup or log;
 * the alias and the chosen icon are the user's own settings and may be backed up.
 */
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

/**
 * A battery level worth showing, or null when it must stay hidden: the platform reports unknown as a negative
 * value (the hidden battery broadcast uses -1), and unknown is never drawn as 0 %.
 */
fun bluetoothBatteryPercent(reported: Int): Int? = reported.takeIf { it in 0..MAX_BATTERY_PERCENT }

private const val MAX_BATTERY_PERCENT = 100
