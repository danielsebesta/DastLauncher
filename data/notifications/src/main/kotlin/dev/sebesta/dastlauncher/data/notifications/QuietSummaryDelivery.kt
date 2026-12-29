package dev.sebesta.dastlauncher.data.notifications

import kotlinx.coroutines.flow.Flow

interface QuietSummaryDelivery {
    val enabled: Flow<Boolean>

    fun show(count: Int, apps: Int, ticket: Long): Boolean

    fun clear()

    companion object {
        const val RECEIPT = "dev.sebesta.dastlauncher.QUIET_SUMMARY_RECEIPT"
    }
}
