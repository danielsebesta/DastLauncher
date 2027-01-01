package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.core.common.StopSharingAfterLastSubscriber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn

internal fun <T> Flow<T>.shareWhileSearching(scope: CoroutineScope): Flow<T> =
    shareIn(scope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber.inWholeMilliseconds), replay = 1)
