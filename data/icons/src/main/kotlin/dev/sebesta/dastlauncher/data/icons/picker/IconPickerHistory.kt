package dev.sebesta.dastlauncher.data.icons.picker

import kotlinx.coroutines.flow.Flow

/**
 * Recents and favourites of the icon picker, by item key ([IconPickerItem.key]).
 *
 * Keys, not items: a recent pack drawable whose pack was uninstalled simply does not resolve against
 * the current catalogue and is dropped from the section, and a relabelled symbol keeps its place.
 * Neither list is per-app; they are the person's own shortlist across all apps. Both live on the
 * device only and are part of the settings backup like the choices themselves.
 */
interface IconPickerHistoryRepository {
    /** Most recently picked keys first, at most [IconPickerHistory.MAX_RECENTS]. */
    val recents: Flow<List<String>>

    /** Favourite keys in the order they were favourited. */
    val favourites: Flow<List<String>>

    /** Records a pick: the key moves to the front of recents, duplicates collapse. */
    suspend fun recordPick(key: String)

    /** Adds or removes a favourite; answers the new favourite state of [key]. */
    suspend fun toggleFavourite(key: String): Boolean

    suspend fun clearRecents()
}

/** The pure list rules behind [IconPickerHistoryRepository], testable without storage. */
object IconPickerHistory {
    const val MAX_RECENTS = 24
    const val MAX_FAVOURITES = 96

    /** [recents] with [key] picked: front, once, capped. */
    fun recordPick(recents: List<String>, key: String): List<String> =
        (listOf(key) + recents.filter { it != key }).take(MAX_RECENTS)

    /** [favourites] with [key] toggled: appended when added, removed when present, capped. */
    fun toggleFavourite(favourites: List<String>, key: String): List<String> =
        if (key in favourites) favourites - key else (favourites + key).take(MAX_FAVOURITES)

    /**
     * The items a section shows: [keys] resolved against the current [catalogue] in key order, keys
     * that no longer resolve (uninstalled pack, deleted image) dropped, each item once. The section
     * header hides itself when this is empty.
     */
    fun resolve(keys: List<String>, catalogue: List<IconPickerItem>): List<IconPickerItem> {
        if (keys.isEmpty() || catalogue.isEmpty()) return emptyList()
        val byKey = catalogue.associateBy { it.key }
        return keys.mapNotNull { byKey[it] }.distinctBy { it.key }
    }

    /** One stored line per key; keys never contain a newline because they are built from ids. */
    internal fun encode(keys: List<String>): String = keys.joinToString("\n")

    internal fun decode(raw: String?): List<String> =
        raw?.split('\n')?.map { it.trim() }?.filter { it.isNotEmpty() }?.distinct().orEmpty()
}
