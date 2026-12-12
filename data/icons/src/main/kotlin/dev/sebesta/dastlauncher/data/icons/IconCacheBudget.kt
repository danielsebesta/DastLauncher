package dev.sebesta.dastlauncher.data.icons

private const val BYTES_PER_PIXEL = 4L
private const val BYTES_PER_MEGABYTE = 1024L * 1024L
private const val PERCENT = 100L
private const val SHARE_PERCENT = 6L
private const val MIN_ICONS = 64L
private const val MAX_ICONS = 600L

/**
 * How many bytes the icon memory cache may hold: a share of the app's memory class, but never less than a screenful
 * of icons with the rows around it, and never more than a long list needs, however much memory the device has.
 */
internal fun iconMemoryCacheBytes(memoryClassMb: Int, iconSizePx: Int): Long {
    val bytesPerIcon = iconSizePx.toLong() * iconSizePx * BYTES_PER_PIXEL
    val share = memoryClassMb.toLong() * BYTES_PER_MEGABYTE * SHARE_PERCENT / PERCENT
    return share.coerceIn(MIN_ICONS * bytesPerIcon, MAX_ICONS * bytesPerIcon)
}
