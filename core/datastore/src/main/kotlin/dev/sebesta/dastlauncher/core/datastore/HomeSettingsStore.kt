package dev.sebesta.dastlauncher.core.datastore

import kotlinx.coroutines.flow.Flow

interface HomeSettingsStore {
    val settings: Flow<HomeSettings>

    suspend fun setShowAlphabetOnHome(show: Boolean)

    suspend fun setHomeDimPercent(percent: Int)

    suspend fun setActionButtonActions(tap: ActionButtonAction, swipeUp: ActionButtonAction)
}
