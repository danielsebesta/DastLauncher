package dev.sebesta.dastlauncher.feature.apppopup.logic

internal fun popupBackGrowth(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - progress.coerceIn(0f, 1f) * PopupMetrics.ROW_POPUP_BACK_SHRINK
