package dev.sebesta.dastlauncher.data.search.preferences

import javax.inject.Qualifier

/** The search preferences store, distinct from other modules' qualified stores. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SearchPreferencesDataStore
