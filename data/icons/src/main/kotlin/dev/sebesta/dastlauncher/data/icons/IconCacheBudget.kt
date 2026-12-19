package dev.sebesta.dastlauncher.data.icons

import kotlin.math.min

private const val BYTES_PER_PIXEL = 4L
private const val BYTES_PER_MEGABYTE = 1024L * 1024L
private const val PERCENT = 100L
private const val SHARE_PERCENT = 12L
private const val MIN_ICONS = 64L
private const val MAX_CACHE_MEGABYTES = 24L

internal fun iconMemoryCacheBytes(memoryClassMb: Int, iconSizePx: Int): Long {
    val bytesPerIcon = iconSizePx.toLong() * iconSizePx * BYTES_PER_PIXEL
    val share = min(
        memoryClassMb.toLong() * BYTES_PER_MEGABYTE * SHARE_PERCENT / PERCENT,
        MAX_CACHE_MEGABYTES * BYTES_PER_MEGABYTE,
    )
    val floor = min(MIN_ICONS * bytesPerIcon, share)
    return share.coerceAtLeast(floor)
}
