package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import kotlinx.coroutines.flow.Flow

interface NotificationRules {
    val apps: Flow<List<NoticeOptions>>
    suspend fun change(change: NoticeRuleChange)
}
