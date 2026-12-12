package dev.sebesta.dastlauncher.data.search.provider

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import kotlin.time.Duration.Companion.seconds

private val StopSharingAfterLastSubscriber = 5.seconds

/**
 * Keeps a source's entries in memory while search is open and drops them shortly after the last screen leaves, so a
 * keystroke never reads contacts or shortcuts again (rules 68 and 71). The read runs in [scope], never on the caller's
 * dispatcher, so the frame of the keystroke does not wait for another app's provider.
 */
internal fun <T> Flow<T>.shareWhileSearching(scope: CoroutineScope): Flow<T> =
    shareIn(scope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber.inWholeMilliseconds), replay = 1)
