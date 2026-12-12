package dev.sebesta.dastlauncher.feature.home.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Holds the defaults until the settings feature provides stored values. */
@Singleton
internal class InMemoryHomePreferencesSource @Inject constructor() : HomePreferencesSource {
    override val preferences: Flow<HomePreferences> = MutableStateFlow(HomePreferences())
}
