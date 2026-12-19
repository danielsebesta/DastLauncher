package dev.sebesta.dastlauncher.data.search.provider

import dev.sebesta.dastlauncher.data.usage.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

fun interface ProfileAccess {
    fun accessibleProfiles(): Flow<Set<ProfileKind>>

    companion object {
        val Unrestricted = ProfileAccess { flowOf(ProfileKind.entries.toSet()) }
    }
}
