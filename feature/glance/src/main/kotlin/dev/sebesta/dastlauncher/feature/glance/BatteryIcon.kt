package dev.sebesta.dastlauncher.feature.glance

import androidx.annotation.DrawableRes
import kotlin.math.roundToInt

private const val FULL_PERCENT = 100f

private val levels = listOf(
    R.drawable.glance_ic_battery_0,
    R.drawable.glance_ic_battery_1,
    R.drawable.glance_ic_battery_2,
    R.drawable.glance_ic_battery_3,
    R.drawable.glance_ic_battery_4,
    R.drawable.glance_ic_battery_5,
    R.drawable.glance_ic_battery_6,
    R.drawable.glance_ic_battery_full,
)

@DrawableRes
internal fun batteryIcon(percent: Int): Int {
    val level = percent / FULL_PERCENT * levels.lastIndex
    return levels[level.roundToInt().coerceIn(levels.indices)]
}
