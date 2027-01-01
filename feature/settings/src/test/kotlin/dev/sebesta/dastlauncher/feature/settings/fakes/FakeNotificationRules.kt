package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.data.notifications.NotificationRules
import kotlinx.coroutines.flow.flowOf

internal class FakeNotificationRules : NotificationRules {
    override val apps = flowOf(emptyList<NoticeOptions>())

    override suspend fun change(change: NoticeRuleChange) = Unit
}
