package dev.sebesta.dastlauncher.data.homerole

import kotlinx.coroutines.flow.Flow

interface HomeRoleRepository {
    val isHomeApp: Flow<Boolean>

    fun refresh()
}
