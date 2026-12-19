package dev.sebesta.dastlauncher.core.datastore

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit

object ResettableStores {
    fun dataStore(name: String, store: DataStore<Preferences>): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            store.edit { preferences -> preferences.clear() }
        }
    }

    fun database(name: String, context: Context): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            context.deleteDatabase(name)
        }
    }

    @SuppressLint("ApplySharedPref")
    fun sharedPreferences(name: String, context: Context): ResettableStore = object : ResettableStore {
        override val name = name

        override suspend fun reset() {
            context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()
        }
    }
}
