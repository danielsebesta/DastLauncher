package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import android.content.pm.LauncherApps
import android.os.UserManager
import android.service.notification.StatusBarNotification
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppDisplayName
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.NoticeOptions
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationFlags
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationGroup
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationRanking
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.notices.notificationPrivateFacts
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class StatusBarNotificationMapper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appIndex: AppIndexRepository,
    private val contents: NotificationContentReader,
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val profiles = NotificationProfiles(context)

    fun map(
        notification: StatusBarNotification,
        importance: NotificationImportance,
        matchesInterruptionFilter: Boolean,
        labels: NotificationLabels = NotificationLabels(),
        hints: NotificationHints = NotificationHints(),
    ): IncomingNotification {
        val profile = profiles.of(notification.user)
        val index = appIndex.index.value
        val facts = profile.id.toLongOrNull()?.let(index::notificationPrivateFacts)
        return IncomingNotification(
            key = notification.key,
            options = index.entriesOf(notification.packageName, profile.id.toLongOrNull() ?: -1L)
                .firstOrNull { it.acceptsRules() }?.let {
                    NoticeOptions(
                        notification.packageName,
                        it.label,
                        notification.notification.channelId,
                        hints.channelName,
                    )
                },
            app = AppTarget(
                packageName = notification.packageName,
                label = if (facts.skipLabelLookup(profile.kind, index.status)) {
                    AppDisplayName.fromPackage(notification.packageName)
                } else {
                    labels.of(notification.packageName, profile.id) {
                        labelOf(notification, index, profile.id.toLongOrNull())
                    }
                },
                profile = profile,
            ),
            postedAtMillis = notification.postTime,
            content = contents.read(notification, hints.conversationShortcutId),
            ranking = NotificationRanking(importance, matchesInterruptionFilter, hints.showsBadge, hints.ranked),
            flags = flagsOf(notification),
            contentIntent = notification.notification.run { contentIntent ?: fullScreenIntent },
            actions = NotificationActionReader.actions(notification.notification, hints.actions),
            replyAction = NotificationActionReader.reply(notification.notification, hints.replies),
        )
    }

    private fun labelOf(notification: StatusBarNotification, index: AppIndex, profileSerial: Long?): String {
        val packageName = notification.packageName
        val listed = profileSerial?.let { index.entriesOf(packageName, it).firstOrNull()?.label }
        if (listed != null) return AppDisplayName.of(listed, packageName)
        val info = runCatching { launcherApps.getApplicationInfo(packageName, 0, notification.user) }.getOrNull()
        val label = runCatching { info?.loadLabel(context.packageManager) }.getOrNull()
        return AppDisplayName.of(label, packageName, info?.className)
    }

    private fun flagsOf(notification: StatusBarNotification): NotificationFlags {
        val posted = notification.notification
        val flags = posted.flags
        return NotificationFlags(
            group = notification.groupKey?.takeIf { notification.isGroup }?.let {
                NotificationGroup(key = it, summary = flags and Notification.FLAG_GROUP_SUMMARY != 0)
            },
            ongoingEvent = flags and Notification.FLAG_ONGOING_EVENT != 0,
            clearable = notification.isClearable,
            secret = posted.visibility == Notification.VISIBILITY_SECRET,
            mediaSession =
            runCatching { posted.extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) }.getOrNull() == true,
            autoCancel = flags and Notification.FLAG_AUTO_CANCEL != 0,
        )
    }
}

internal fun profileKindForUserType(userType: String?): ProfileKind = when (userType) {
    UserManager.USER_TYPE_PROFILE_MANAGED -> ProfileKind.WORK
    UserManager.USER_TYPE_PROFILE_PRIVATE -> ProfileKind.PRIVATE
    null -> ProfileKind.PRIVATE
    else -> ProfileKind.CLONE
}
