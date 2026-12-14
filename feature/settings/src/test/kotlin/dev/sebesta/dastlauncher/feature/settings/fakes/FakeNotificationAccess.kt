package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.data.notifications.NotificationAccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeNotificationAccess(granted: Boolean = false) : NotificationAccess {
    val grantedState = MutableStateFlow(granted)
    var refreshes = 0
        private set

    override val granted: Flow<Boolean> = grantedState

    override fun refresh() {
        refreshes++
    }

    override fun rebind() = Unit
}
