package dev.sebesta.dastlauncher.data.media

import javax.inject.Qualifier

/** The process-long scope media session monitoring runs in. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class MediaScope
