package dev.sebesta.dastlauncher.data.homerole

import kotlinx.coroutines.flow.Flow

interface HomeRoleRepository {
    val isHomeApp: Flow<Boolean>

    /**
     * Reads the role again. Apps cannot observe role changes, so callers refresh whenever the user may have
     * changed the home app, such as on resume.
     */
    fun refresh()
}
