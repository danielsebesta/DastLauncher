package dev.sebesta.dastlauncher.core.designsystem.wallpaper

// Fine enough that the dim stops within a percent of what the text needs.
private const val DIM_STEP = 0.01f

// The strongest dim home ever draws on its own: the user's own maximum.
private const val MAX_EFFECTIVE_DIM = 0.8f

/**
 * The dim home draws over the wallpaper: [dim], the user's choice, raised only as far as large text on the wallpaper
 * needs to keep 3:1 over every colour the wallpaper reports, its muted tone included (night lane, bug 8). A dark
 * wallpaper, or a bright one whose text turns dark, already reads at [dim] and keeps it, so home is never darker than
 * the text needs. A wallpaper that reports no colours keeps [dim]: its text sits on the fixed scrim.
 *
 * @param dim from 0 (none) to 1 (black).
 */
fun effectiveWallpaperDim(hint: WallpaperHint, dim: Float): Float {
    val chosen = dim.coerceIn(0f, 1f)
    if (hint.colors.isEmpty() || chosen >= MAX_EFFECTIVE_DIM) return chosen
    var candidate = chosen
    while (candidate < MAX_EFFECTIVE_DIM && !largeTextReads(hint, candidate)) {
        candidate = (candidate + DIM_STEP).coerceAtMost(MAX_EFFECTIVE_DIM)
    }
    return candidate
}

/** Whether the clock's ink and its muted tone both keep 3:1 over every colour [hint] reports under [dim]. */
internal fun largeTextReads(hint: WallpaperHint, dim: Float): Boolean {
    val colors = resolveOnWallpaperColors(hint, dim)
    return dimmedBackgrounds(hint, dim).all { background ->
        contrast(colors.onWallpaper, background) >= MIN_LARGE_TEXT_CONTRAST &&
            contrast(colors.onWallpaperMuted, background) >= MIN_LARGE_TEXT_CONTRAST
    }
}
