package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.data.library.AppKey
import kotlinx.coroutines.flow.Flow

internal interface SuggestionDismissalSource {
    val dismissed: Flow<Set<AppKey>>

    suspend fun dismiss(key: AppKey)

    suspend fun restore(key: AppKey)
}
