package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Qualifier

/** The scope calendar fetches run on: window requests in, completed event lists out. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GlanceScope
