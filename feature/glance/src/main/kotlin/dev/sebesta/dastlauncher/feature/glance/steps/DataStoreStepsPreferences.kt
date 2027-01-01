package dev.sebesta.dastlauncher.feature.glance.steps

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.readableData
import dev.sebesta.dastlauncher.feature.glance.GlanceScope
import dev.sebesta.dastlauncher.feature.glance.glancePreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DataStoreStepsPreferences internal constructor(
    private val store: DataStore<Preferences>,
    scope: CoroutineScope,
) : StepsPreferences {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @GlanceScope scope: CoroutineScope,
    ) : this(context.glancePreferencesStore, scope)

    override val enabled: StateFlow<Boolean> = store.readableData()
        .map { it[STEPS] ?: false }
        .stateIn(scope, SharingStarted.Eagerly, false)

    override suspend fun setEnabled(on: Boolean) {
        store.edit { it[STEPS] = on }
    }

    private companion object {
        val STEPS = booleanPreferencesKey("steps")
    }
}
