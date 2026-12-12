package dev.sebesta.dastlauncher.data.search

import javax.inject.Qualifier

/** The process-long scope the providers that read from other apps run in. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class SearchScope
