package dev.sebesta.dastlauncher.data.notifications.inbox

/**
 * In-memory notifications for Home and the app sheet.
 *
 * The caller posts records it already read from the system. Nothing here is written to a file,
 * and revoking access drops every record.
 */
internal class NotificationStore(
    internal val ownPackageName: String,
    settings: NotificationSettings = NotificationSettings(),
) {
    private val lock = Any()
    private val memory = NotificationMemory(settings)

    fun updateSettings(settings: NotificationSettings) = synchronized(lock) {
        memory.settings = settings
    }

    fun setInterruptionFilter(filter: InterruptionFilter) = synchronized(lock) {
        memory.interruptionFilter = filter
    }

    fun post(notification: IncomingNotification) = synchronized(lock) {
        memory.ingest(notification, ownPackageName)
    }

    /** Same rules as [post]. An update that becomes ignorable removes the key. */
    fun replace(notification: IncomingNotification) = synchronized(lock) {
        memory.ingest(notification, ownPackageName)
    }

    fun remove(key: String) = synchronized(lock) {
        memory.remove(key)
    }

    /** The stored record for [key], or null when it is not kept. Its intents never leave this module. */
    fun find(key: String): IncomingNotification? = synchronized(lock) {
        memory.find(key)
    }

    /** Drops the notification when it is auto-cancel, because Home already launched it. True when dropped. */
    fun onOpened(key: String): Boolean = synchronized(lock) {
        memory.onOpened(key)
    }

    /**
     * Pauses a work or clone profile, or locks Private Space.
     * Cached rows for that profile are dropped; they are not restored when it returns.
     */
    fun setProfileAvailable(profileId: String, available: Boolean) = synchronized(lock) {
        memory.setProfileAvailable(profileId, available)
    }

    fun revokeAccess() = synchronized(lock) {
        memory.clear()
    }

    fun snapshot(): InboxSnapshot {
        val view = synchronized(lock) { memory.view() }
        return projectNotifications(view)
    }
}
