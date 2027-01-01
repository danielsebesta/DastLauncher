package dev.sebesta.dastlauncher.data.notifications

import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeQuietDelivery(enabled: Boolean = true) : QuietSummaryDelivery {
    override val enabled = MutableStateFlow(enabled)
    var ticket = 0L
    var allowed = true
    var cleared = false

    override fun show(count: Int, apps: Int, ticket: Long): Boolean {
        this.ticket = ticket
        return allowed
    }

    override fun clear() {
        cleared = true
    }
}
