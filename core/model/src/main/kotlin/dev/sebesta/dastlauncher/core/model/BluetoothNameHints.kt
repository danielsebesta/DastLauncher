package dev.sebesta.dastlauncher.core.model

import java.text.Normalizer
import java.util.Locale

private class NameHint(val icon: BluetoothDeviceIcon, val parts: List<String>, val words: Set<String> = emptySet())

internal fun bluetoothIconFromName(name: String?): BluetoothDeviceIcon? {
    if (name.isNullOrBlank()) return null
    val folded = name.folded()
    val words = name.words()
    return nameHints.firstOrNull { hint ->
        hint.parts.any { it in folded } || hint.words.any { it in words }
    }?.icon
}

internal fun namesARadio(name: String?): Boolean = name != null && "radio" in name.words()

private fun String.words(): Set<String> = replace(camelBoundary, " ").folded().split(notLetters).toSet()

private fun String.folded(): String = Normalizer.normalize(this, Normalizer.Form.NFD)
    .replace(accents, "")
    .lowercase(Locale.ROOT)
    .replace('ł', 'l')
    .replace('ı', 'i')

private val accents = Regex("\\p{Mn}+")
private val camelBoundary = Regex("(?<=\\p{Ll})(?=\\p{Lu})")
private val notLetters = Regex("[^\\p{L}]+")

private val nameHints = listOf(
    NameHint(BluetoothDeviceIcon.Headphones, parts = listOf("airpods max")),
    NameHint(
        icon = BluetoothDeviceIcon.Earbuds,
        parts = listOf("airpod", "earbud", "ear bud", "earpod", "buds", "nothing ear", "in-ear", "wf-1000", "wf-c"),
        words = setOf("tws"),
    ),
    NameHint(
        icon = BluetoothDeviceIcon.Headphones,
        parts = listOf(
            "headphone", "headset", "quietcomfort", "wh-1000", "wh-ch", "sluchatk", "sluchadl", "sluchawk", "kopfhorer",
            "auricular", "auricolar", "ecouteur", "koptelefoon", "fulhallgato", "kulaklik", "навушник", "наушник",
            "سماعات", "אוזניות",
        ),
        words = setOf("casque", "cuffie", "fone", "fones"),
    ),
    NameHint(
        icon = BluetoothDeviceIcon.Watch,
        parts = listOf("watch", "smartband", "fitbit", "amazfit", "forerunner", "hodink", "zegarek", "годинник"),
        words = setOf("band", "fenix", "reloj", "relogio", "montre", "orologio", "horloge"),
    ),
    NameHint(
        icon = BluetoothDeviceIcon.Speaker,
        parts = listOf("speaker", "soundbar", "soundlink", "boombox", "reproduktor", "lautsprecher"),
    ),
    NameHint(
        icon = BluetoothDeviceIcon.Car,
        parts = listOf("carplay", "carkit", "autoradio", "media nav", "medianav", "skoda", "volkswagen", "mercedes"),
        words = setOf(
            "car", "auto", "dacia", "audi", "bmw", "vw", "seat", "cupra", "ford", "opel", "vauxhall",
            "renault", "peugeot", "citroen", "fiat", "toyota", "lexus", "honda", "hyundai", "kia", "mazda", "nissan",
            "suzuki", "subaru", "mitsubishi", "volvo", "tesla", "porsche", "jeep", "chevrolet", "jaguar",
        ),
    ),
    NameHint(BluetoothDeviceIcon.Keyboard, parts = listOf("keyboard", "klavesnic")),
    NameHint(BluetoothDeviceIcon.Mouse, parts = listOf("mx master"), words = setOf("mouse")),
    NameHint(
        icon = BluetoothDeviceIcon.Gamepad,
        parts = listOf("gamepad", "dualsense", "dualshock", "joy-con", "xbox"),
        words = setOf("controller"),
    ),
)
