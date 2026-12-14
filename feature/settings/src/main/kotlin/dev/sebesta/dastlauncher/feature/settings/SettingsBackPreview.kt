package dev.sebesta.dastlauncher.feature.settings

/**
 * Calm predictive-back preview for a settings sub-page: a small shrink and fade toward the root. With
 * [reducedMotion] the page stays full size until the gesture commits (instant close, no mid-gesture motion).
 */
internal fun settingsBackScale(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - BACK_SCALE_DELTA * progress.coerceIn(0f, 1f)

internal fun settingsBackAlpha(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - BACK_ALPHA_DELTA * progress.coerceIn(0f, 1f)

private const val BACK_SCALE_DELTA = 0.08f
private const val BACK_ALPHA_DELTA = 0.2f
