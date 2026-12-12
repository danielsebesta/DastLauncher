package dev.sebesta.dastlauncher.feature.glance

/**
 * The header's settings (glance spec section 4). Only the two tap targets exist so far; the settings screen that
 * writes the rest arrives with the settings milestone, and the defaults below are what a fresh install runs with.
 */
internal interface GlancePreferences {
    /** "Clock tap opens": the system Clock app at its alarms by default. */
    val clockTapTarget: GlanceTapTarget

    /** "Date tap opens": the default calendar app at today by default. */
    val dateTapTarget: GlanceTapTarget
}
