package dev.sebesta.dastlauncher.data.notifications

import kotlinx.coroutines.flow.Flow

interface NotificationAccess {
    val granted: Flow<Boolean>

    fun refresh()

    fun rebind()
}
