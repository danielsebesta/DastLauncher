package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/**
 * The adaptive slot: the first rule that qualifies wins (glance spec 2.3).
 *
 * The rule list is the extension point. Calendar events rank above the alarm, but they need `READ_CALENDAR` and are
 * not part of the first cut, so the list in `GlanceModule` holds the alarm and the battery only.
 */
internal class DeviceGlanceSlots @Inject constructor(
    private val rules: List<@JvmSuppressWildcards GlanceSlotRule>,
) : GlanceSlots {
    override fun slotAt(nowMillis: Long): GlanceSlot? = rules.firstNotNullOfOrNull { it.slotAt(nowMillis) }
}
