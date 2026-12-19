package dev.sebesta.dastlauncher.data.icons.picker

import kotlinx.coroutines.flow.Flow

interface IconPickerHistoryRepository {
    val recents: Flow<List<String>>

    val favourites: Flow<List<String>>

    suspend fun recordPick(key: String)

    suspend fun toggleFavourite(key: String): Boolean

    suspend fun clearRecents()
}

object IconPickerHistory {
    const val MAX_RECENTS = 24
    const val MAX_FAVOURITES = 96

    fun recordPick(recents: List<String>, key: String): List<String> =
        (listOf(key) + recents.filter { it != key }).take(MAX_RECENTS)

    fun toggleFavourite(favourites: List<String>, key: String): List<String> =
        if (key in favourites) favourites - key else (favourites + key).take(MAX_FAVOURITES)

    fun resolve(keys: List<String>, catalogue: List<IconPickerItem>): List<IconPickerItem> {
        if (keys.isEmpty() || catalogue.isEmpty()) return emptyList()
        val byKey = catalogue.associateBy { it.key }
        return keys.mapNotNull { byKey[it] }.distinctBy { it.key }
    }

    internal fun encode(keys: List<String>): String = keys.joinToString("\n")

    internal fun decode(raw: String?): List<String> =
        raw?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() }?.distinct().orEmpty()
}
