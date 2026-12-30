package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class StoredNotificationRules @Inject constructor(
    private val store: LauncherSettingsStore,
    private val index: AppIndexRepository,
    delivery: QuietSummaryDelivery,
) : NotificationRules {
    val policy = combine(store.notificationRules.distinctUntilChanged(), delivery.enabled, ::NoticePolicy)

    private val channelNames = MutableStateFlow<Map<String, String>>(emptyMap())

    fun observeChannels(policy: NoticePolicy, visible: Sequence<NoticeOptions>) {
        channelNames.value = policy.channelNames(channelNames.value, visible)
    }

    fun forgetChannels() {
        channelNames.value = emptyMap()
    }

    override val apps = combine(index.index, policy, channelNames) { current, rules, names ->
        current.entries.asSequence().filter { it.acceptsRules() }.distinctBy { it.id.packageName }
            .map { rules.forSettings(NoticeOptions(it.id.packageName, it.label), names) }.toList()
    }

    override suspend fun change(change: NoticeRuleChange) {
        val app = change.target.packageName
        if (index.index.value.entries.none { it.id.packageName == app && it.acceptsRules() }) return
        store.updateNotificationRules { NoticePolicy(it).changed(change) }
    }
}
