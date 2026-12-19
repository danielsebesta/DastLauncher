package dev.sebesta.dastlauncher.data.search.provider

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

internal fun <T> Flow<T>.shareWhileSearching(scope: CoroutineScope): Flow<T> =
    shareIn(scope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber.inWholeMilliseconds), replay = 1)
