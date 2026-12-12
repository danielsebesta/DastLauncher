package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.usage.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Which profiles search may read. A locked Private Space is left out and yields no rows at all, not even a count; when
 * it locks while search is open, the flow emits again and its rows disappear at once (rule 63).
 */
fun interface ProfileAccess {
    fun accessibleProfiles(): Flow<Set<ProfileKind>>

    companion object {
        val Unrestricted = ProfileAccess { flowOf(ProfileKind.entries.toSet()) }
    }
}
