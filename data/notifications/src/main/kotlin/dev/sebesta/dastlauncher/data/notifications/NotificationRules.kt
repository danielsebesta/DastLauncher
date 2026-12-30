package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface NotificationRules {
    val apps: Flow<List<NoticeOptions>>
    suspend fun change(change: NoticeRuleChange)

    object Empty : NotificationRules {
        override val apps = flowOf(emptyList<NoticeOptions>())
        override suspend fun change(change: NoticeRuleChange) = Unit
    }
}
