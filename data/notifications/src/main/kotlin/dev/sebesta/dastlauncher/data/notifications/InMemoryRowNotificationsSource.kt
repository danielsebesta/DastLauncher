package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.NoticeRuleChange
import dev.sebesta.dastlauncher.core.model.NoticeSnooze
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@Suppress("TooManyFunctions")
internal class InMemoryRowNotificationsSource @Inject constructor(
    private val store: NotificationStore,
    settingsStore: LauncherSettingsStore,
    private val appIndex: AppIndexRepository,
    private val pictures: NotificationPictureCache,
    internal val intentHandlers: NotificationIntentHandlerRegistration,
    @NotificationsScope private val scope: CoroutineScope,
    private val rules: StoredNotificationRules? = null,
) : RowNotificationsSource {
    private val lock = Any()
    private val summaries = GroupSummaries()
    internal val quiet = QuietInbox()
    private var storedKeys: Set<String> = emptySet()
    private var settings = NotificationSettings()
    private var unlockedPrivateSerial: Long? = null
    private val rowsState = MutableStateFlow<Map<NotificationAppKey, AppNotifications>>(emptyMap())
    private val sheetsState = MutableStateFlow<Map<NotificationAppKey, AppSheet>>(emptyMap())

    override val rows: Flow<Map<NotificationAppKey, AppNotifications>> = rowsState.asStateFlow()

    override val sheets: Flow<Map<NotificationAppKey, AppSheet>> = sheetsState.asStateFlow()

    private val policies = MutableStateFlow(if (rules == null) NoticePolicy.Default else null)
    internal val policy get() = policies.value

    override val summarySheets = combine(sheets, quiet.sheets, policies) { active, saved, policy ->
        mergeSummarySheets(
            active,
            saved.mapValues { (_, sheet) ->
                sheet.copy(
                    primary = sheet.primary.map { entry ->
                        entry.copy(options = entry.options?.let { policy?.apply(it) })
                    },
                )
            },
        )
    }

    override fun snooze(key: String, duration: NoticeSnooze) {
        val handler = synchronized(lock) {
            val entry = store.find(key) ?: return
            if (!entry.flags.clearable || entry.flags.ongoingEvent || entry.flags.group?.summary == true) return
            intentHandlers.current() ?: return
        }
        handler.snooze(key, duration.delay(java.time.ZonedDateTime.now()).toMillis())
    }

    override fun changeRule(change: NoticeRuleChange) {
        scope.launch { rules?.change(change) }
    }

    override fun clearCollected(keys: Set<String>) = quiet.dismissAll(keys)

    override fun markSummaryRead(key: String) {
        quiet.dismiss(key)
    }

    override fun open(key: String): Boolean = synchronized(lock) {
        quiet.intent(key)?.let { return@synchronized intentHandlers.current()?.fire(it) == true }
        val intent = store.find(key)?.contentIntent ?: return@synchronized false
        val handler = intentHandlers.current() ?: return@synchronized false
        if (!handler.fire(intent)) return@synchronized false
        if (store.onOpened(key)) {
            handler.cancel(key)
            summaries.leftWithoutChildren(setOf(key)).forEach(handler::cancel)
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
        if (text.isBlank()) return@synchronized false
        val replyAction = store.find(key)?.replyAction?.takeIf { it.id == actionId }
            ?: return@synchronized false
        intentHandlers.current()?.fireReply(replyAction, text) ?: false
    }

    override fun dismiss(key: String) = synchronized(lock) {
        if (quiet.dismiss(key)) return@synchronized
        val record = store.find(key) ?: return@synchronized
        if (!record.flags.clearable) return@synchronized
        val handler = intentHandlers.current()
        handler?.cancel(key)
        summaries.leftWithoutChildren(setOf(key)).forEach { handler?.cancel(it) }
        store.remove(key)
        storedKeys = storedKeys - key
        publish()
    }

    override fun dismissAll(keys: List<String>) = synchronized(lock) {
        val clearableKeys = keys.filter { store.find(it)?.flags?.clearable == true }
        if (clearableKeys.isEmpty()) return@synchronized
        intentHandlers.current()?.cancelAll(clearableKeys + summaries.leftWithoutChildren(clearableKeys.toSet()))
        clearableKeys.forEach(store::remove)
        storedKeys = storedKeys - clearableKeys.toSet()
        publish()
    }

    init {
        scope.launch { rules?.policy?.collect(::applyPolicy) }
        scope.launch { settingsStore.respectDoNotDisturb.collect(::setRespectDoNotDisturb) }
        scope.launch { appIndex.index.collect(::applyIndex) }
    }

    internal fun applyPolicy(policy: NoticePolicy) = synchronized(lock) {
        policies.value = policy
        settings = settings.copy(policy = policy)
        store.updateSettings(settings)
        publish()
    }

    internal fun applyIndex(index: AppIndex) = synchronized(lock) {
        if (index.status != AppIndexStatus.Ready) return@synchronized
        quiet.retain(index::canCollect)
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

    internal fun setRespectDoNotDisturb(respect: Boolean) = synchronized(lock) {
        if (settings.respectDoNotDisturb == respect) return@synchronized
        settings = settings.copy(respectDoNotDisturb = respect)
        store.updateSettings(settings)
        publish()
    }

    fun replaceAll(notifications: List<IncomingNotification>, filter: InterruptionFilter) = synchronized(lock) {
        store.setInterruptionFilter(filter)
        summaries.read(notifications)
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

    fun remove(key: String) = synchronized(lock) {
        summaries.leftWithoutChildren(setOf(key))
        store.remove(key)
        storedKeys = storedKeys - key
        publish()
    }

    fun setProfileAvailable(profileSerial: Long, available: Boolean) = synchronized(lock) {
        store.setProfileAvailable(profileSerial.toString(), available)
        publish()
    }

    fun clear() = synchronized(lock) {
        store.revokeAccess()
        summaries.clear()
        quiet.clear()
        rules?.forgetChannels()
        storedKeys = emptySet()
        publish()
    }

    private fun publish() {
        pictures.retain(storedKeys)
        val snapshot = store.snapshot()
        policy?.let { active ->
            rules?.observeChannels(
                active,
                snapshot.sheets.asSequence().flatMap { it.primary.asSequence() + it.silent.asSequence() }
                    .mapNotNull { it.options },
            )
        }
        val previews = snapshot.homePreviews.associateByApp { it.packageName to it.profile }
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

internal fun HomePreview.toRowPreview() = RowNotificationPreview(
    key = key,
    text = text,
    postedAtMillis = postedAtMillis,
    clearable = clearable,
    title = title,
    own = own,
    avatar = avatar,
    attachment = attachment,
    sender = sender,
)

private inline fun <T> List<T>.associateByApp(identity: (T) -> Pair<String, ProfileRef>): Map<NotificationAppKey, T> =
    mapNotNull { item ->
        val (packageName, profile) = identity(item)
        profile.serialOrNull()?.let { NotificationAppKey(packageName, it) to item }
    }.toMap()

private fun ProfileRef.serialOrNull(): Long? = id.toLongOrNull()
