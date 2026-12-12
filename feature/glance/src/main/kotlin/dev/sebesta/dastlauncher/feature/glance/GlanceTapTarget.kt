package dev.sebesta.dastlauncher.feature.glance

/**
 * An app the user bound a header tap to (glance spec section 4, "Clock tap opens" and "Date tap opens").
 *
 * @property packageName the app, or null for the system default: the Clock app at its alarms, or the calendar at
 *   today.
 * @property className the entry point inside [packageName]; null opens the app's launcher activity.
 */
internal data class GlanceTapTarget(
    val packageName: String? = null,
    val className: String? = null,
) {
    companion object {
        /** The tap opens the system app, which is what a fresh install does. */
        val SystemDefault = GlanceTapTarget()
    }
}
