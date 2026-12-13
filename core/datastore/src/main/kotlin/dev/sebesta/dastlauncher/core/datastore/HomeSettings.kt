package dev.sebesta.dastlauncher.core.datastore

/**
 * The stored home settings (design brief sections 1, 3 and 5).
 *
 * @property showAlphabetOnHome whether the rail's glyphs show on home at rest; the touch strip works either way.
 *   Default on: the alphabet strip is visible on the edge at rest (maintainer decision, 2026-12-13).
 * @property homeDimPercent the black dim over the wallpaper behind home, from 0 to [MAX_DIM_PERCENT].
 * @property actionButtonTap what a tap on the action button runs.
 * @property actionButtonSwipeUp what a swipe up from the action button runs.
 */
data class HomeSettings(
    val showAlphabetOnHome: Boolean = true,
    val homeDimPercent: Int = DEFAULT_DIM_PERCENT,
    val actionButtonTap: ActionButtonAction = ActionButtonAction.Search,
    val actionButtonSwipeUp: ActionButtonAction = ActionButtonAction.Camera,
) {
    companion object {
        const val DEFAULT_DIM_PERCENT = 25

        // The ceiling the settings slider and the backup format already name (customisation rule 46); the shipped
        // default above stays the shipped installs' value, so widening the ceiling moves nothing for them.
        const val MAX_DIM_PERCENT = 80
    }
}
