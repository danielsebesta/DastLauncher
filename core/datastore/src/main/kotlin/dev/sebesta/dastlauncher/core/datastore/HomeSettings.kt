package dev.sebesta.dastlauncher.core.datastore

data class HomeSettings(
    val showAlphabetOnHome: Boolean = true,
    val homeDimPercent: Int = DEFAULT_DIM_PERCENT,
    val actionButtonTap: ActionButtonAction = ActionButtonAction.Search,
    val actionButtonSwipeUp: ActionButtonAction = ActionButtonAction.Camera,
) {
    companion object {
        const val DEFAULT_DIM_PERCENT = 25

        const val MAX_DIM_PERCENT = 80
    }
}
