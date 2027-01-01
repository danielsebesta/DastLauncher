package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

fun DataStore<Preferences>.readableData(): Flow<Preferences> = data.catch { cause ->
    if (cause is IOException) emit(emptyPreferences()) else throw cause
}
