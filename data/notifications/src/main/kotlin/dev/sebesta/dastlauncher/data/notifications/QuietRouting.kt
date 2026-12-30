package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.os.Process
import android.service.notification.StatusBarNotification
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.NoticeRule
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.isPresent
import dev.sebesta.dastlauncher.data.notifications.inbox.summary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind as NoticeProfile

@Singleton
internal class QuietRouting @Inject constructor(
    private val publisher: QuietSummaryDelivery,
    private val index: AppIndexRepository,
    private val source: InMemoryRowNotificationsSource,
    @NotificationsScope scope: CoroutineScope,
    focus: ActiveFocusMode? = null,
) {
    private val enabled = publisher.enabled.stateIn(scope, SharingStarted.Eagerly, false)
    private val focusMode = focus?.mode
    private val arrivals = ConcurrentHashMap<String, Long>()
    private var waiting = emptyMap<String, Long>()
    private var receipt = android.os.SystemClock.elapsedRealtimeNanos()

    fun posted(post: StatusBarNotification, ownPackage: String) {
        if (post.packageName == ownPackage) return
        val grouping = enabled.value || focusMode?.value?.hidden?.isNotEmpty() == true
        if (grouping && post.canBundle() &&
            arrivals.size < QuietInbox.LIMIT
        ) {
            arrivals[post.key] = post.postTime
        } else {
            arrivals.remove(post.key)
        }
    }

    fun removed(key: String) {
        arrivals.remove(key)
    }

    fun reset() {
        arrivals.clear()
        waiting = emptyMap()
        publisher.clear()
    }

    fun route(
        records: List<IncomingNotification>,
        active: List<StatusBarNotification>,
        ownPackage: String,
        cancel: (String) -> Unit,
    ): Set<String> {
        if (arrivals.isEmpty() && waiting.isEmpty()) return emptySet()
        val current = active.associateBy { it.key }
        val candidates = records.filter { record ->
            arrivals[record.key] == record.postedAtMillis &&
                current[record.key]?.canBundle() == true && eligible(record)
        }
        val stamps = candidates.associate { it.key to it.postedAtMillis }
        records.filterNot { it.key in stamps }.forEach { arrivals.remove(it.key, it.postedAtMillis) }
        if (waiting.isNotEmpty() && stamps == waiting) {
            return collectConfirmed(candidates, active, ownPackage, cancel)
        }
        if (waiting.isNotEmpty() && candidates.isEmpty()) source.quiet.refresh()
        waiting = emptyMap()
        if (candidates.isNotEmpty()) {
            receipt++
            if (source.quiet.plan(candidates, publisher, receipt)) {
                waiting = stamps
            } else {
                stamps.forEach { (key, time) -> arrivals.remove(key, time) }
            }
        }
        return emptySet()
    }

    private fun eligible(record: IncomingNotification): Boolean {
        val policy = source.policy ?: return false
        val options = record.options ?: return false
        val rule = policy.apply(options).effective
        val apps = index.index.value
        val serial = record.app.profile.id.toLongOrNull() ?: return false
        val hidden = focusMode?.value?.hidden.orEmpty()
        val isFocusHidden = apps.entriesOf(record.app.packageName, serial).any { it.isModeHidden(hidden) }
        return when {
            isFocusHidden && rule != NoticeRule.Normal -> record.canBundle(apps, NoticeRule.Summary)
            enabled.value -> record.canBundle(apps, rule)
            else -> false
        }
    }

    private fun collectConfirmed(
        candidates: List<IncomingNotification>,
        active: List<StatusBarNotification>,
        ownPackage: String,
        cancel: (String) -> Unit,
    ): Set<String> {
        val confirmed = active.any {
            it.packageName == ownPackage && it.notification.extras?.getLong(QuietSummaryDelivery.RECEIPT) == receipt
        }
        waiting = emptyMap()
        val moved = candidates.filter { record ->
            arrivals.remove(record.key, record.postedAtMillis) && confirmed && eligible(record) &&
                source.quiet.collect(record, cancel)
        }
        if (moved.size != candidates.size) source.quiet.refresh()
        return moved.mapTo(mutableSetOf()) { it.key }
    }
}

private fun StatusBarNotification.canBundle(): Boolean =
    user == Process.myUserHandle() && isClearable && !isOngoing &&
        notification.group == null && notification.category in quietCategories &&
        notification.fullScreenIntent == null &&
        notification.flags and (Notification.FLAG_FOREGROUND_SERVICE or Notification.FLAG_GROUP_SUMMARY) == 0 &&
        notification.extras?.containsKey(Notification.EXTRA_MESSAGES) != true

private val quietCategories = setOf(null, Notification.CATEGORY_PROMO, Notification.CATEGORY_RECOMMENDATION)

internal fun AppIndex.canCollect(app: NotificationAppKey): Boolean =
    status == AppIndexStatus.Ready && entriesOf(app.packageName, app.profileSerial).any { it.acceptsRules() }

internal fun AppEntry.acceptsRules() =
    profileKind == ProfileKind.Personal && hiddenLevel == HiddenLevel.Shown &&
        !isSelf && !isSuspended && !isArchived && !isSystemApp && !isProfilePaused

internal fun IncomingNotification.canBundle(index: AppIndex, rule: NoticeRule = NoticeRule.Default): Boolean {
    val serial = app.profile.id.toLongOrNull() ?: return false
    return ranking.ranked && matchesRule(
        rule,
    ) && safeToRemove() && plainContent() && ranking.matchesInterruptionFilter &&
        app.profile.kind == NoticeProfile.PERSONAL &&
        index.canCollect(NotificationAppKey(app.packageName, serial)) &&
        summary().let { it.title.isNotBlank() || it.text.isNotBlank() }
}

private fun IncomingNotification.matchesRule(rule: NoticeRule): Boolean {
    if (rule == NoticeRule.Normal || rule == NoticeRule.Hide) return false
    return when (ranking.importance) {
        NotificationImportance.LOW, NotificationImportance.MIN -> true
        NotificationImportance.DEFAULT -> rule == NoticeRule.Summary
        else -> false
    }
}

private fun IncomingNotification.safeToRemove() =
    flags.clearable && !flags.ongoingEvent && !flags.secret && !flags.mediaSession && flags.group?.summary != true

private fun IncomingNotification.plainContent() =
    content.progress?.isPresent() != true && content.messages.isEmpty() && content.chronometer == null &&
        !content.systemRedacted && !content.email && replyAction == null && actions.isEmpty()
