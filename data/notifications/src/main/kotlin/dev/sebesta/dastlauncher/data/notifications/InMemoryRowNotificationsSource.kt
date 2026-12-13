package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.notifications.inbox.HomePreview
import dev.sebesta.dastlauncher.data.notifications.inbox.IncomingNotification
import dev.sebesta.dastlauncher.data.notifications.inbox.InterruptionFilter
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationSettings
import dev.sebesta.dastlauncher.data.notifications.inbox.NotificationStore
import dev.sebesta.dastlauncher.data.notifications.model.AppSheet
import dev.sebesta.dastlauncher.data.notifications.model.ProfileRef
import dev.sebesta.dastlauncher.data.notifications.notices.NotificationVisibility
import dev.sebesta.dastlauncher.data.notifications.notices.classifyNotificationVisibility
import dev.sebesta.dastlauncher.data.notifications.notices.notificationVisibilityInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The one in-memory copy of what the system delivered, and what every surface reads from.
 *
 * The listener hands over a whole snapshot at a time rather than single events: a key can change importance, a group
 * can lose its summary, and Do Not Disturb can start while the launcher sits open, and a rebuild sees all three. The
 * records live in [NotificationStore]; this class publishes the row indicators derived from them and drops the keys
 * that are no longer there.
 */
@Singleton
// One small function per surface operation reads better than fewer large ones.
@Suppress("TooManyFunctions")
internal class InMemoryRowNotificationsSource @Inject constructor(
    private val store: NotificationStore,
    settingsStore: LauncherSettingsStore,
    private val appIndex: AppIndexRepository,
    @NotificationsScope scope: CoroutineScope,
) : RowNotificationsSource {
    private val lock = Any()
    private var storedKeys: Set<String> = emptySet()
    private var settings = NotificationSettings()
    private var unlockedPrivateSerial: Long? = null
    private val rowsState = MutableStateFlow<Map<NotificationAppKey, AppNotifications>>(emptyMap())
    private val sheetsState = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())

    /** Filled by the listener service, the only component that can cancel a notification in the system. */
    internal val intentHandlers = NotificationIntentHandlerRegistration()

    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = rowsState.asStateFlow()

    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = sheetsState.asStateFlow()

    override fun open(key: String): Boolean = synchronized(lock) {
        val intent = store.find(key)?.contentIntent ?: return@synchronized false
        val handler = intentHandlers.current() ?: return@synchronized false
        if (!handler.fire(intent)) return@synchronized false
        // An auto-cancel notification is gone the moment its intent fired, not when the system confirms (rule 17).
        if (store.onOpened(key)) {
            storedKeys = storedKeys - key
            publish()
        }
        true
    }

    override fun perform(key: String, actionId: String): Boolean = synchronized(lock) {
        val intent = store.find(key)?.actions?.firstOrNull { it.id == actionId }?.intent
            ?: return@synchronized false
        intentHandlers.current()?.fire(intent) ?: false
    }

    override fun reply(key: String, actionId: String, text: String): Boolean = synchronized(lock) {
        val replyAction = store.find(key)?.replyAction?.takeIf { it.id == actionId }
            ?: return@synchronized false
        val handler = intentHandlers.current() ?: return@synchronized false
        if (!handler.fireReply(replyAction.intent, replyAction.remoteInput, text)) return@synchronized false
        // A sent reply is the delivery the owning app asked for; an auto-cancel one is gone at once, as on open.
        if (store.onOpened(key)) {
            storedKeys = storedKeys - key
            publish()
        }
        true
    }

    override fun dismiss(key: String) = synchronized(lock) {
        val record = store.find(key) ?: return@synchronized
        if (!record.flags.clearable) return@synchronized
        intentHandlers.current()?.cancel(key)
        store.remove(key)
        storedKeys = storedKeys - key
        publish()
    }

    override fun dismissAll(keys: List<String>) = synchronized(lock) {
        val clearableKeys = keys.filter { store.find(it)?.flags?.clearable == true }
        if (clearableKeys.isEmpty()) return@synchronized
        intentHandlers.current()?.cancelAll(clearableKeys)
        clearableKeys.forEach(store::remove)
        storedKeys = storedKeys - clearableKeys.toSet()
        publish()
    }

    init {
        // The choice is watched here, not only at snapshot time, so flipping it re-draws the rows at once.
        scope.launch { settingsStore.respectDoNotDisturb.collect(::setRespectDoNotDisturb) }
        // The index is the production source of the visibility facts: locking the private space, pausing a
        // profile or losing the space purges its rows here too, not only on the system's broadcast (spec §2.7).
        scope.launch { appIndex.index.collect(::applyIndex) }
    }

    /** Mirrors every ready index into the store's profile availability; a lock purges that profile at once. */
    internal fun applyIndex(index: AppIndex) = synchronized(lock) {
        if (index.status != AppIndexStatus.Ready) return@synchronized
        index.profiles.forEach { profile ->
            store.setProfileAvailable(profile.serial.toString(), available = !profile.isPaused)
        }
        val space = index.privateSpace
        if (space != null) {
            store.setProfileAvailable(space.serial.toString(), available = !space.isLocked)
        }
        val unlockedSerial = space?.takeUnless { it.isLocked }?.serial
        if (unlockedPrivateSerial != null && unlockedPrivateSerial != unlockedSerial) {
            store.setProfileAvailable(requireNotNull(unlockedPrivateSerial).toString(), available = false)
        }
        unlockedPrivateSerial = unlockedSerial
        publish()
    }

    /** Applies the Do Not Disturb choice; with it off, suppressed notifications badge and preview as before. */
    internal fun setRespectDoNotDisturb(respect: Boolean) = synchronized(lock) {
        if (settings.respectDoNotDisturb == respect) return@synchronized
        settings = settings.copy(respectDoNotDisturb = respect)
        store.updateSettings(settings)
        publish()
    }

    /** Replaces the stored set with one snapshot read from the system (spec §2.1 rule 6). */
    fun replaceAll(notifications: List<IncomingNotification>, filter: InterruptionFilter) = synchronized(lock) {
        store.setInterruptionFilter(filter)
        // The classifier's input is built here, from the record and the index: locked-private records — a known
        // locked space, or a serial no profile of a ready index knows — classify as dropped (spec rule 8), so
        // they reach neither a preview nor a badge nor a sheet. An unlocked private record is kept: the
        // projection gives it a badge and a sheet in the private section only, never a home preview.
        val index = appIndex.index.value
        val groupChildren = notifications
            .filter { it.flags.group?.summary == false }
            .mapTo(mutableSetOf()) { notification -> notification.groupIdentity() }
        val kept = notifications.filterNot { notification ->
            val input = index.notificationVisibilityInput(
                notification = notification,
                ownPackageName = store.ownPackageName,
                hasActiveGroupChild = notification.flags.group?.summary == true &&
                    notification.groupIdentity() in groupChildren,
                settings = settings,
            )
            classifyNotificationVisibility(input) == NotificationVisibility.Drop
        }
        val next = kept.associateBy { it.key }
        (storedKeys - next.keys).forEach(store::remove)
        next.values.forEach(store::replace)
        storedKeys = next.keys
        publish()
    }

    /** One notification went away; the rest stay as they were. */
    fun remove(key: String) = synchronized(lock) {
        store.remove(key)
        storedKeys = storedKeys - key
        publish()
    }

    /**
     * A profile became unavailable (Private Space locked, a profile paused): drop its records now instead of waiting
     * for their removal callbacks (spec section 2.7).
     */
    fun setProfileAvailable(profileSerial: Long, available: Boolean) = synchronized(lock) {
        store.setProfileAvailable(profileSerial.toString(), available)
        publish()
    }

    /** Access was revoked or the listener went away: nothing may stay behind (spec section 2.1 rule 7). */
    fun clear() = synchronized(lock) {
        store.revokeAccess()
        storedKeys = emptySet()
        publish()
    }

    private fun publish() {
        val snapshot = store.snapshot()
        val previews = snapshot.homePreviews.associateByApp { it.packageName to it.profile }
        // Private Space rows carry their own badge and sheet, never a home preview (spec 2.7).
        val counts = (snapshot.badges + snapshot.privateSpaceBadges).associateByApp { it.packageName to it.profile }
        val sheets = (snapshot.sheets + snapshot.privateSpaceSheets).associateByApp { it.packageName to it.profile }
        val keys = previews.keys + counts.keys
        rowsState.value = keys.associateWith { key ->
            val badge = counts[key]
            AppNotifications(
                key = key,
                count = badge?.count ?: 0,
                exceedsCap = badge?.exceedsCap == true,
                preview = previews[key]?.toRowPreview(),
            )
        }
        sheetsState.value = sheets
    }
}

/** The newest notification of an app, as the row under it reads it. */
internal fun HomePreview.toRowPreview() = RowNotificationPreview(
    key = key,
    text = text,
    postedAtMillis = postedAtMillis,
    clearable = clearable,
)

private inline fun <T> List<T>.associateByApp(identity: (T) -> Pair<String, ProfileRef>): Map<NotificationAppKey, T> =
    mapNotNull { item ->
        val (packageName, profile) = identity(item)
        profile.serialOrNull()?.let { NotificationAppKey(packageName, it) to item }
    }.toMap()

/** The inbox keeps a profile as text; the number it was built from is the profile's own serial. */
private fun ProfileRef.serialOrNull(): Long? = id.toLongOrNull()

private fun IncomingNotification.groupIdentity(): String =
    "${app.packageName}|${app.profile.id}|${flags.group?.key}"
