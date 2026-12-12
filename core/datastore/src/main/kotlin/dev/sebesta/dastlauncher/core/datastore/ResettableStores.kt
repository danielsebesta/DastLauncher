package dev.sebesta.dastlauncher.core.datastore

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit

/**
 * Factories for the kinds of persistent store the app uses. Each takes the store's name first, which is the string
 * the store is created with, so that `StoreRegistrationTest` can match the registration to the store.
 */
object ResettableStores {
    /** A Preferences DataStore. Clearing through the store keeps it valid whether or not it was already opened. */
    fun dataStore(name: String, store: DataStore<Preferences>): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            store.edit { preferences -> preferences.clear() }
        }
    }

    /** A Room database, deleted together with its journal and write-ahead-log files. */
    fun database(name: String, context: Context): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            context.deleteDatabase(name)
        }
    }

    /** A SharedPreferences file, cleared in place so that an instance that is already loaded stays valid. */
    @SuppressLint("ApplySharedPref") // commit: the file must be empty before the guard writes the new install ID
    fun sharedPreferences(name: String, context: Context): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }
    }
}
