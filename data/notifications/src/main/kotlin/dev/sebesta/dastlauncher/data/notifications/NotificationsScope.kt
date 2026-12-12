package dev.sebesta.dastlauncher.data.notifications

import javax.inject.Qualifier

/** The scope the settings preference is watched on, so a change lands without a new system snapshot. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class NotificationsScope
