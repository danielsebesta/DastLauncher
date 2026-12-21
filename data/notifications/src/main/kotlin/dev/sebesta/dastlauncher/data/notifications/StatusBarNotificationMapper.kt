package dev.sebesta.dastlauncher.data.notifications

import android.app.Notification
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import android.service.notification.StatusBarNotification
import androidx.annotation.RequiresApi
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.model.AppDisplayName
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.notifications.inbox.AppTarget
import dev.sebesta.dastlauncher.data.notifications.inbox.ConversationLine
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingAction
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingReplyAction
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationContent
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationFlags
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationGroup
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationImportance
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationRanking
import dev.sebesta.dastlauncher.data.notifications.model.ProfileKind
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.model.ProgressReport
import dev.sebesta.dastlauncher.data.notifications.notices.notificationPrivateFacts
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class StatusBarNotificationMapper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appIndex: AppIndexRepository,
) {
    private val userManager = context.getSystemService(UserManager::class.java)
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun map(
        notification: StatusBarNotification,
        importance: NotificationImportance,
        matchesInterruptionFilter: Boolean,
    ): IncomingNotification {
        val profile = profileOf(notification.user)
        val index = appIndex.index.value
        val facts = profile.id.toLongOrNull()?.let(index::notificationPrivateFacts)
        return IncomingNotification(
            key = notification.key,
            app = AppTarget(
                packageName = notification.packageName,
                label = if (facts.skipLabelLookup(profile.kind, index.status)) {
                    AppDisplayName.fromPackage(notification.packageName)
                } else {
                    labelOf(notification, index, profile.id.toLongOrNull())
                },
                profile = profile,
            ),
            postedAtMillis = notification.postTime,
            content = contentOf(notification.notification),
            ranking = NotificationRanking(importance, matchesInterruptionFilter),
            flags = flagsOf(notification),
            contentIntent = notification.notification.contentIntent,
            actions = actionsOf(notification.notification),
            replyAction = replyActionOf(notification.notification),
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

    private fun profileOf(user: UserHandle): ProfileRef = ProfileRef(
        id = userManager.getSerialNumberForUser(user).toString(),
        kind = kindOf(user),
    )

    private fun kindOf(user: UserHandle): ProfileKind = when {
        user == Process.myUserHandle() -> ProfileKind.PERSONAL
        Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM -> ProfileKind.WORK
        else -> typedKindOf(user)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    private fun typedKindOf(user: UserHandle): ProfileKind =
        profileKindForUserType(runCatching { launcherApps.getLauncherUserInfo(user) }.getOrNull()?.userType)

    private fun contentOf(notification: Notification): NotificationContent {
        val extras = runCatching { notification.extras }.getOrNull()
        return NotificationContent(
            title = extras.text(Notification.EXTRA_TITLE),
            body = extras.text(Notification.EXTRA_TEXT),
            bigText = extras.text(Notification.EXTRA_BIG_TEXT),
            messages = messagesOf(extras),
            progress = progressOf(extras),
            publicTitle = runCatching { notification.publicVersion?.extras }.getOrNull()
                .text(Notification.EXTRA_TITLE),
            publicBody = runCatching { notification.publicVersion?.extras }.getOrNull()
                .text(Notification.EXTRA_TEXT),
        )
    }

    private fun messagesOf(extras: Bundle?): List<ConversationLine> {
        val bundles = runCatching { extras?.getParcelableArray(Notification.EXTRA_MESSAGES) }.getOrNull()
            ?: return emptyList()
        return bundles.filterIsInstance<Bundle>().mapNotNull { message ->
            runCatching {
                val text = message.getCharSequence("text")?.toString().orEmpty()
                if (text.isBlank()) {
                    null
                } else {
                    val sender = message.getCharSequence("sender")?.toString().orEmpty().ifEmpty {
                        message.getParcelableCompat<android.app.Person>("sender_person")?.name?.toString()
                            .orEmpty()
                    }
                    ConversationLine(sender, text)
                }
            }.getOrNull()
        }
    }

    private inline fun <reified T : Parcelable> Bundle.getParcelableCompat(key: String): T? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelable(key, T::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelable(key) as? T
        }

    private fun progressOf(extras: Bundle?): ProgressReport? = runCatching {
        val current = extras?.getInt(Notification.EXTRA_PROGRESS, ABSENT_PROGRESS) ?: ABSENT_PROGRESS
        val max = extras?.getInt(Notification.EXTRA_PROGRESS_MAX, 0) ?: 0
        val indeterminate = extras?.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false) ?: false
        if (current == ABSENT_PROGRESS && max == 0 && !indeterminate) {
            null
        } else {
            ProgressReport(current = current.coerceAtLeast(0), max = max, indeterminate = indeterminate)
        }
    }.getOrNull()

    private fun flagsOf(notification: StatusBarNotification): NotificationFlags {
        val posted = notification.notification
        val flags = posted.flags
        return NotificationFlags(
            group = posted.group?.let {
                NotificationGroup(key = it, summary = flags and Notification.FLAG_GROUP_SUMMARY != 0)
            },
            ongoingEvent = flags and Notification.FLAG_ONGOING_EVENT != 0,
            clearable = notification.isClearable,
            secret = posted.visibility == Notification.VISIBILITY_SECRET,
            privateVisibility = posted.visibility == Notification.VISIBILITY_PRIVATE,
            mediaSession =
            runCatching { posted.extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) }.getOrNull() == true,
            autoCancel = flags and Notification.FLAG_AUTO_CANCEL != 0,
        )
    }

    private fun Bundle?.text(key: String): String =
        this?.let { runCatching { it.getCharSequence(key)?.toString() }.getOrNull() }.orEmpty()

    private companion object {
        const val ABSENT_PROGRESS = -1
    }
}

private fun actionsOf(notification: Notification): List<IncomingAction> =
    notification.actions.orEmpty().mapIndexedNotNull { index, action ->
        val label = action.title?.toString().orEmpty()
        val intent = action.actionIntent
        if (label.isBlank() || intent == null || !action.remoteInputs.isNullOrEmpty()) {
            null
        } else {
            IncomingAction(id = index.toString(), label = label, intent = intent)
        }
    }

private fun replyActionOf(notification: Notification): IncomingReplyAction? =
    notification.actions.orEmpty().mapIndexedNotNull { index, action ->
        val intent = action.actionIntent ?: return@mapIndexedNotNull null
        val input = action.remoteInputs?.firstOrNull { it.allowFreeFormInput } ?: return@mapIndexedNotNull null
        IncomingReplyAction(
            id = index.toString(),
            label = action.title?.toString().orEmpty(),
            intent = intent,
            remoteInput = input,
        )
    }.firstOrNull()

internal fun profileKindForUserType(userType: String?): ProfileKind = when (userType) {
    UserManager.USER_TYPE_PROFILE_MANAGED -> ProfileKind.WORK
    UserManager.USER_TYPE_PROFILE_PRIVATE -> ProfileKind.PRIVATE
    null -> ProfileKind.PRIVATE
    else -> ProfileKind.CLONE
}
