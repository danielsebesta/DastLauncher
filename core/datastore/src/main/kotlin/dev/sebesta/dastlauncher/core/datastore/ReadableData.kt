package dev.sebesta.dastlauncher.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import java.io.IOException
import kotlin.time.Duration.Companion.seconds

private val FirstRetryPause = 1.seconds
private val LongestRetryPause = 30.seconds

private val UnreadStandIn: Preferences = mutablePreferencesOf().toPreferences()

val Preferences.isStored: Boolean
    get() = this !== UnreadStandIn

fun DataStore<Preferences>.readableData(): Flow<Preferences> = flow {
    var answered = false
    var pause = FirstRetryPause
    emitAll(
        data.onEach {
            answered = true
            pause = FirstRetryPause
        }.retryWhen { cause, _ ->
            if (cause !is IOException) return@retryWhen false
            if (!answered) {
                answered = true
                emit(UnreadStandIn)
            }
            delay(pause)
            pause = (pause * 2).coerceAtMost(LongestRetryPause)
            true
        },
    )
}
