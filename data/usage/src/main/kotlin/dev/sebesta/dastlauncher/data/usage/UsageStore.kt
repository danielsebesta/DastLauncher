package dev.sebesta.dastlauncher.data.usage

/**
 * How often and how recently items were opened. Shared by favourites and search. Implementations never record
 * Private Space items, and record nothing while [RankingSpeed.Off] is set.
 */
interface UsageStore {
    /** Scores decayed to now, at the current [RankingSpeed]. */
    suspend fun snapshot(): UsageSnapshot

    /** Raises the item's score by 1. */
    suspend fun recordOpen(key: UsageKey)

    /** Deletes every record ("Clear search usage"). */
    suspend fun clear()
}
