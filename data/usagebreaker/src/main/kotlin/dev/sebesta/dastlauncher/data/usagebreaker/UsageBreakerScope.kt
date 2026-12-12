package dev.sebesta.dastlauncher.data.usagebreaker

import javax.inject.Qualifier

/** The process-long scope the usage breaker store reads its DataStore in. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
internal annotation class UsageBreakerScope
