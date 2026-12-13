package dev.sebesta.dastlauncher.data.notifications.inbox

internal class NotificationMemory(
    settings: NotificationSettings,
) {
    var settings: NotificationSettings = settings
    var interruptionFilter: InterruptionFilter = InterruptionFilter.ALL

    private val records = linkedMapOf<String, SequencedNotification>()
    private val unavailableProfileIds = mutableSetOf<String>()
    private var nextSequence = 0L

    fun ingest(notification: IncomingNotification, ownPackageName: String) {
        if (notification.isDropped(ownPackageName, unavailableProfileIds)) {
            records.remove(notification.key)
            return
        }
        nextSequence += 1
        records[notification.key] = SequencedNotification(notification, nextSequence)
    }

    fun remove(key: String) {
        records.remove(key)
    }

    fun find(key: String): IncomingNotification? = records[key]?.notification

    /** True when the record was dropped, which is only the auto-cancel case. */
    fun onOpened(key: String): Boolean {
        val current = records[key] ?: return false
        if (!current.notification.flags.autoCancel) return false
        records.remove(key)
        return true
    }

    fun setProfileAvailable(profileId: String, available: Boolean) {
        if (available) {
            unavailableProfileIds.remove(profileId)
            return
        }
        unavailableProfileIds.add(profileId)
        val stale = records.filterValues { it.notification.app.profile.id == profileId }.keys.toList()
        stale.forEach(records::remove)
    }

    fun clear() {
        records.clear()
    }

    fun view(): NotificationView = NotificationView(
        records = records.values.toList(),
        settings = settings,
        interruptionFilter = interruptionFilter,
    )
}

internal data class SequencedNotification(
    val notification: IncomingNotification,
    val sequence: Long,
)

internal data class NotificationView(
    val records: List<SequencedNotification>,
    val settings: NotificationSettings,
    val interruptionFilter: InterruptionFilter,
)
