package dev.sebesta.dastlauncher.core.datastore

import javax.inject.Qualifier

/** The one preferences store the launcher settings live in, distinct from other modules' unqualified stores. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SettingsDataStore
