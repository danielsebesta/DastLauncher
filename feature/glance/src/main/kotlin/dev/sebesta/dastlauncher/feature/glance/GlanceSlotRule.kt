package dev.sebesta.dastlauncher.feature.glance

/**
 * One candidate for the adaptive slot. [DeviceGlanceSlots] asks the rules in the order they are provided and shows
 * the first item that qualifies, so a new source needs its own rule and its place in that list, nothing else.
 */
internal interface GlanceSlotRule {
    /** The item this rule shows now, or null when it does not qualify. */
    fun slotAt(nowMillis: Long): GlanceSlot?
}
