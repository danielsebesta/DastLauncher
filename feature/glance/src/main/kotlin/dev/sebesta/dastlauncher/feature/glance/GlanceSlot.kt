package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

/**
 * The one contextual item the header shows below the date (glance spec 2.3).
 *
 * Calendar events rank above both of these, but they need `READ_CALENDAR` and are not part of the first cut; they
 * join as another rule in `GlanceModule`'s list.
 */
@Immutable
sealed interface GlanceSlot {
    /** The next alarm, already written the way the device writes a time. */
    @Immutable
    data class Alarm(val time: String) : GlanceSlot

    /** The battery, shown while it asks for attention or while the device charges. */
    @Immutable
    data class Battery(val percent: Int, val kind: Kind) : GlanceSlot {
        /** Which of the three battery messages the slot shows. */
        enum class Kind { Charging, Low, Saver }
    }
}
