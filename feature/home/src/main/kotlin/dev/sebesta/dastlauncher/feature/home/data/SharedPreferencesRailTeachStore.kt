package dev.sebesta.dastlauncher.feature.home.data

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val RAIL_TEACH_PREFERENCES = "onboarding"
private const val KEY_TIMES_SHOWN = "rail_teach_times_shown"

@Singleton
internal class SharedPreferencesRailTeachStore @Inject constructor(
    @ApplicationContext context: Context,
) : RailTeachStore {
    private val preferences = context.getSharedPreferences(RAIL_TEACH_PREFERENCES, Context.MODE_PRIVATE)
    private val shown = MutableStateFlow(preferences.getInt(KEY_TIMES_SHOWN, 0))

    override val timesShown: Flow<Int> = shown.asStateFlow()

    override fun recordShown() {
        val next = preferences.getInt(KEY_TIMES_SHOWN, 0) + 1
        preferences.edit { putInt(KEY_TIMES_SHOWN, next) }
        shown.value = next
    }
}
