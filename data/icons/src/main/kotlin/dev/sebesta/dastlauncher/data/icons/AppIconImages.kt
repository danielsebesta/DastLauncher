package dev.sebesta.dastlauncher.data.icons

import javax.inject.Qualifier

/** The image loader that only loads app icons, so it is never mistaken for another Coil loader in the app. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class AppIconImages
