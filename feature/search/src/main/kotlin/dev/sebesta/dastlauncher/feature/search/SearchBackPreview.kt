package dev.sebesta.dastlauncher.feature.search

internal fun searchBackAlpha(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - progress.coerceIn(0f, 1f)
