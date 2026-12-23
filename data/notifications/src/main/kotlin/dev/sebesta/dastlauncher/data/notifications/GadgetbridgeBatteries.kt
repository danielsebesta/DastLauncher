package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification

internal object GadgetbridgeBatteries {
    private const val CONNECTION_CHANNEL = "gadgetbridge connection status"
    private const val FULL = 100

    private val packages = listOf("nodomain.freeyourgadget.gadgetbridge", "com.espruino.gadgetbridge")
    private val percentage = Regex("(\\d{1,3})\\s?%")
    private val namedState = Regex("(.+) \\((.*)\\)")

    fun of(packageName: String, notification: Notification): List<CompanionBattery> {
        val fromGadgetbridge = packages.any { packageName == it || packageName.startsWith("$it.") }
        if (!fromGadgetbridge || notification.channelId != CONNECTION_CHANNEL) return emptyList()
        val extras = notification.extras
        val text = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            ?: return emptyList()
        val lines = text.lines().map(String::trim).filter(String::isNotEmpty)
        val several = lines.map { namedState.matchEntire(it) }
        if (several.isNotEmpty() && several.none { it == null }) {
            return several.filterNotNull().mapNotNull { line -> battery(line.groupValues[1], line.groupValues[2]) }
        }
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        return listOfNotNull(battery(title, lines.joinToString(" ")))
    }

    private fun battery(deviceName: String, state: String): CompanionBattery? {
        val percent = percentage.find(state)?.groupValues?.get(1)?.toInt()?.takeIf { it <= FULL }
        val name = deviceName.trim().takeIf { it.isNotEmpty() }
        return if (percent != null && name != null) CompanionBattery(name, percent) else null
    }
}
