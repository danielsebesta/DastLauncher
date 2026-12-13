package dev.sebesta.dastlauncher.feature.search

/**
 * Opacity of the search surface while a predictive back gesture runs. Progress 0 keeps search fully opaque; progress
 * 1 reveals home behind it. With [reducedMotion] the surface stays opaque until the gesture commits (instant close).
 */
internal fun searchBackAlpha(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - progress.coerceIn(0f, 1f)
