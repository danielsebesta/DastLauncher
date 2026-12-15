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
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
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
import dev.sebesta.dastlauncher.data.notifications.notices.NotificationPrivateFacts
import dev.sebesta.dastlauncher.data.notifications.notices.dropsAsLockedPrivate
import dev.sebesta.dastlauncher.data.notifications.notices.notificationPrivateFacts
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Turns one notification the system delivered into the facts the inbox stores.
 *
 * The inbox knows nothing about Android, so everything it needs — text, flags, progress, the profile — is read here and
 * handed over as plain values. Nothing is written anywhere.
 */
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
                // A locked private profile's label is never resolved: the package name is all a dropped record
                // may carry, and asking the system for the label of a locked space could leak it into memory.
                label = if (facts.skipLabelLookup(profile.kind, index.status)) {
                    notification.packageName
                } else {
                    labelOf(notification.packageName)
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

    private fun labelOf(packageName: String): String = runCatching {
        context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(packageName, 0)).toString()
    }.getOrDefault(packageName)

    /**
     * Profiles are typed the same way the app index types them: the private space and work profiles only look different
     * to the launcher on Android 15 and newer.
     */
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

    /**
     * Each messaging line is a bundle with `text` and `sender` entries (and, from the platform, a `sender_person`).
     * The AndroidX reader for these bundles is package-private, so the two entries the preview needs are read here.
     * A line whose bundle cannot be read is dropped on its own, not with the rest of the conversation.
     */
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

    /**
     * Live updates on Android 16 arrive as `Notification.ProgressStyle`, which has no public reader on a delivered
     * notification, so only the extras' progress is read here.
     */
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
            mediaSession = posted.extras?.containsKey(Notification.EXTRA_MEDIA_SESSION) == true,
            autoCancel = flags and Notification.FLAG_AUTO_CANCEL != 0,
        )
    }

    /** An extra stored under the wrong type throws on read; the field reads as empty instead of dropping the row. */
    private fun Bundle?.text(key: String): String =
        this?.let { runCatching { it.getCharSequence(key)?.toString() }.getOrNull() }.orEmpty()

    private companion object {
        const val ABSENT_PROGRESS = -1
    }
}

/**
 * The notification's own buttons, under the index the system gave them. An action that takes a typed reply is
 * left out here: firing its intent without the reply text would send an empty answer. It is captured separately
 * by [replyActionOf] instead.
 */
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

/**
 * The first action that takes a typed reply, with its first input that allows free-form text (Lumen's NoticeAction
 * mapping: an input without that allowance has no text field to fill, so the action stays uncaptured).
 */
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

/**
 * The kind of a profile the system described (Android 15+). A profile the system does not describe at all may be
 * a private space we were not told of, so it fails safe to [ProfileKind.PRIVATE] instead of clone: a clone is
 * shown on home rows, a private space never is.
 */
internal fun profileKindForUserType(userType: String?): ProfileKind = when (userType) {
    UserManager.USER_TYPE_PROFILE_MANAGED -> ProfileKind.WORK
    UserManager.USER_TYPE_PROFILE_PRIVATE -> ProfileKind.PRIVATE
    null -> ProfileKind.PRIVATE
    else -> ProfileKind.CLONE
}

/**
 * Whether the poster's label must not be resolved: a locked private profile (known from the index, or unknown
 * with a ready index), or a profile typed private while the index is still loading.
 */
internal fun NotificationPrivateFacts?.skipLabelLookup(kind: ProfileKind, status: AppIndexStatus): Boolean =
    this?.let { it.dropsAsLockedPrivate(status) || (kind == ProfileKind.PRIVATE && it.isPrivateSpaceLocked) } == true
