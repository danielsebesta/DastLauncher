package dev.sebesta.dastlauncher.core.designsystem.wallpaper

private const val DIM_STEP = 0.01f

private const val MAX_EFFECTIVE_DIM = 0.8f

fun effectiveWallpaperDim(hint: WallpaperHint, dim: Float): Float {
    val chosen = dim.coerceIn(0f, 1f)
    if (hint.colors.isEmpty() || chosen >= MAX_EFFECTIVE_DIM) return chosen
    var candidate = chosen
    while (candidate < MAX_EFFECTIVE_DIM && !largeTextReads(hint, candidate)) {
        candidate = (candidate + DIM_STEP).coerceAtMost(MAX_EFFECTIVE_DIM)
    }
    return candidate
}

internal fun largeTextReads(hint: WallpaperHint, dim: Float): Boolean {
    val colors = resolveOnWallpaperColors(hint, dim)
    return dimmedBackgrounds(hint, dim).all { background ->
        contrast(colors.onWallpaper, background) >= MIN_LARGE_TEXT_CONTRAST &&
            contrast(colors.onWallpaperMuted, background) >= MIN_LARGE_TEXT_CONTRAST
    }
}
