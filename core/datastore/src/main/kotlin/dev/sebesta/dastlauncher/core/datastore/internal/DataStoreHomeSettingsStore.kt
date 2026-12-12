package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.datastore.HomeSettings
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** The home settings beside the launcher's other settings. An unknown stored action falls back to the default. */
internal class DataStoreHomeSettingsStore(
    private val store: DataStore<Preferences>,
) : HomeSettingsStore {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context.settingsStore)

    override val settings: Flow<HomeSettings> = store.data.map { preferences ->
        val defaults = HomeSettings()
        HomeSettings(
            showAlphabetOnHome = preferences[SHOW_ALPHABET] ?: defaults.showAlphabetOnHome,
            homeDimPercent = (preferences[DIM_PERCENT] ?: defaults.homeDimPercent).coerceDim(),
            actionButtonTap = preferences[BUTTON_TAP].toAction() ?: defaults.actionButtonTap,
            actionButtonSwipeUp = preferences[BUTTON_SWIPE_UP].toAction() ?: defaults.actionButtonSwipeUp,
        )
    }.distinctUntilChanged()

    override suspend fun setShowAlphabetOnHome(show: Boolean) {
        store.edit { it[SHOW_ALPHABET] = show }
    }

    override suspend fun setHomeDimPercent(percent: Int) {
        store.edit { it[DIM_PERCENT] = percent.coerceDim() }
    }

    override suspend fun setActionButtonActions(tap: ActionButtonAction, swipeUp: ActionButtonAction) {
        store.edit { preferences ->
            preferences[BUTTON_TAP] = tap.name
            preferences[BUTTON_SWIPE_UP] = swipeUp.name
        }
    }

    private fun Int.coerceDim(): Int = coerceIn(0, HomeSettings.MAX_DIM_PERCENT)

    private fun String?.toAction(): ActionButtonAction? = ActionButtonAction.entries.firstOrNull { it.name == this }

    private companion object {
        val SHOW_ALPHABET = booleanPreferencesKey("home_show_alphabet")
        val DIM_PERCENT = intPreferencesKey("home_dim_percent")
        val BUTTON_TAP = stringPreferencesKey("home_action_button_tap")
        val BUTTON_SWIPE_UP = stringPreferencesKey("home_action_button_swipe_up")
    }
}
