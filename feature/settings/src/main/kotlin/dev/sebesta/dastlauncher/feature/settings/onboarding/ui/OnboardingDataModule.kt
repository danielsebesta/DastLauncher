package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.Context
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import dev.sebesta.dastlauncher.core.datastore.ResettableStores

@Module
@InstallIn(SingletonComponent::class)
internal interface OnboardingDataModule {
    @Binds
    fun onboardingPreferences(preferences: SharedPreferencesOnboardingPreferences): OnboardingPreferences

    @Binds
    fun defaultAppPackages(packages: IntentDefaultAppPackages): DefaultAppPackages

    companion object {
        @Provides
        @IntoSet
        fun onboardingResettableStore(@ApplicationContext context: Context): ResettableStore =
            ResettableStores.sharedPreferences(ONBOARDING_PREFERENCES, context)
    }
}
