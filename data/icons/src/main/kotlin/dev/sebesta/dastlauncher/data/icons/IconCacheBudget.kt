package dev.sebesta.dastlauncher.data.icons

import kotlin.math.min

private const val BYTES_PER_PIXEL = 4L
private const val BYTES_PER_MEGABYTE = 1024L * 1024L
private const val PERCENT = 100L
private const val SHARE_PERCENT = 6L
private const val MIN_ICONS = 64L
private const val MAX_ICONS = 600L

/**
 * How many bytes the icon memory cache may hold: a share of the app's memory class, but never more than a long list
 * needs, however much memory the device has. The floor of a screenful of icons only applies while it fits inside the
 * share — on a low-heap device the share itself is the ceiling, or the "floor" would claim more than its percentage
 * of the heap.
 */
internal fun iconMemoryCacheBytes(memoryClassMb: Int, iconSizePx: Int): Long {
    val bytesPerIcon = iconSizePx.toLong() * iconSizePx * BYTES_PER_PIXEL
    val share = memoryClassMb.toLong() * BYTES_PER_MEGABYTE * SHARE_PERCENT / PERCENT
    val floor = min(MIN_ICONS * bytesPerIcon, share)
    return share.coerceIn(floor, MAX_ICONS * bytesPerIcon)
}
