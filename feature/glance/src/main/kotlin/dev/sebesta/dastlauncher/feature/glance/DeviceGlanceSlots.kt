package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

internal class DeviceGlanceSlots @Inject constructor(
    private val rules: List<@JvmSuppressWildcards GlanceSlotRule>,
) : GlanceSlots {
    override fun slotAt(nowMillis: Long): GlanceSlot? = rules.firstNotNullOfOrNull { it.slotAt(nowMillis) }
}
