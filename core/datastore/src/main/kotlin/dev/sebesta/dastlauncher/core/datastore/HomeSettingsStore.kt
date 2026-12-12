package dev.sebesta.dastlauncher.core.datastore

import kotlinx.coroutines.flow.Flow

/** The home settings, in the same store as the other launcher settings. New values arrive on [settings]. */
interface HomeSettingsStore {
    val settings: Flow<HomeSettings>

    suspend fun setShowAlphabetOnHome(show: Boolean)

    /** Clamped to 0 to [HomeSettings.MAX_DIM_PERCENT]. */
    suspend fun setHomeDimPercent(percent: Int)

    suspend fun setActionButtonActions(tap: ActionButtonAction, swipeUp: ActionButtonAction)
}
