package dev.sebesta.dastlauncher.data.apps

import javax.inject.Qualifier

/** The process-long scope the app index runs in. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AppsScope
