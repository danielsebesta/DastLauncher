package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

internal const val ONBOARDING_PREFERENCES = "onboarding"
private const val KEY_FINISHED = "finished"

@Singleton
class SharedPreferencesOnboardingPreferences @Inject constructor(
    @ApplicationContext context: Context,
) : OnboardingPreferences {
    private val preferences = context.getSharedPreferences(ONBOARDING_PREFERENCES, Context.MODE_PRIVATE)
    private val finished = MutableStateFlow(preferences.getBoolean(KEY_FINISHED, false))

    override val isFinished: Flow<Boolean> = finished.asStateFlow()

    override fun markFinished() {
        preferences.edit { putBoolean(KEY_FINISHED, true) }
        finished.value = true
    }
}
