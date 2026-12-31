package dev.sebesta.dastlauncher.feature.home.popup

import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import kotlinx.coroutines.Deferred

internal suspend fun popupFirstCards(cards: Deferred<List<RowNotification>>?): List<RowNotification>? = when {
    cards == null -> emptyList()
    cards.isCompleted -> cards.await()
    else -> null
}
