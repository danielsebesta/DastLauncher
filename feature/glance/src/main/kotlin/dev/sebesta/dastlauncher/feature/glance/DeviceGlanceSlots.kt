package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/**
 * The adaptive slot: the first rule that qualifies wins (glance spec 2.3).
 *
 * The rule list is the extension point; [GlanceModule] holds it in priority order.
 */
internal class DeviceGlanceSlots @Inject constructor(
    private val rules: List<@JvmSuppressWildcards GlanceSlotRule>,
) : GlanceSlots {
    override fun slotAt(nowMillis: Long): GlanceSlot? = rules.firstNotNullOfOrNull { it.slotAt(nowMillis) }
}
