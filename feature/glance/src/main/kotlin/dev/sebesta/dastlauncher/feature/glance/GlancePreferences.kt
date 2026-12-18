package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode

/**
 * The header's settings (glance spec section 4). The tap actions are what the clock and the date open; the
 * switches below drive the slot rules and the pure choice in `domain`. [MutableGlancePreferences] / DataStore
 * persists the actions and the menu-sheet switches; [DefaultGlancePreferences] holds the fresh-install
 * defaults matching the spec.
 */
interface GlancePreferences {
    /** "Clock tap opens": the system Clock app at its alarms by default. */
    val clockTapAction: GlanceTapAction

    /** "Date tap opens": the default calendar app at today by default. */
    val dateTapAction: GlanceTapAction

    /** Whether the next calendar event may take the slot (and bring the permission prompt). Off by default. */
    val nextEvent: Boolean

    /** Whether a near alarm may take the slot. On by default. */
    val nextAlarm: Boolean

    /** Battery in the slot: Smart (charging, low, or saver) by default. */
    val batteryMode: BatteryMode

    /** Whether a running timer replaces the date line. On by default. */
    val showRunningTimer: Boolean

    /** Whether the weather chip may show. Off by default. */
    val weather: Boolean

    val clockStyle: GlanceClockStyle

    /** How the dot-matrix style draws its dots; kept while another style shows, read by that style alone. */
    val dotMatrix: DotMatrixClockOptions
}
