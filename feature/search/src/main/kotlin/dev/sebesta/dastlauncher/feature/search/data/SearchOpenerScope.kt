package dev.sebesta.dastlauncher.feature.search.data

import javax.inject.Qualifier

/** The scope search opens things in beyond the view model, such as the Private Space unlock after a tap. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class SearchOpenerScope
