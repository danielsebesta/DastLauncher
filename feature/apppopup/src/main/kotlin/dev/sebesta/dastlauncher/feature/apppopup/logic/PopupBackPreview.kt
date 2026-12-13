package dev.sebesta.dastlauncher.feature.apppopup.logic

/**
 * How far the row popup has grown (1 = full card, 0 = the row) while a predictive back gesture runs. Progress 0 keeps
 * the card fully grown; progress 1 shrinks it by [PopupMetrics.ROW_POPUP_BACK_SHRINK]. With [reducedMotion] the card
 * stays fully grown until the gesture commits (instant collapse).
 */
internal fun popupBackGrowth(progress: Float, reducedMotion: Boolean): Float =
    if (reducedMotion) 1f else 1f - progress.coerceIn(0f, 1f) * PopupMetrics.ROW_POPUP_BACK_SHRINK
