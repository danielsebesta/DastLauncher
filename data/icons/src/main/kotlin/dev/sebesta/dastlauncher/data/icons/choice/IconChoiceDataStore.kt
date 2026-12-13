package dev.sebesta.dastlauncher.data.icons.choice

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import javax.inject.Qualifier

internal const val PER_APP_ICON_CHOICE_STORE = "per_app_icon_choices"

internal val Context.perAppIconChoiceStore by preferencesDataStore(
    name = PER_APP_ICON_CHOICE_STORE,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

internal typealias IconChoicePreferences = Preferences

/** The per-app icon choice store, distinct from other modules' qualified stores. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IconChoiceDataStore
