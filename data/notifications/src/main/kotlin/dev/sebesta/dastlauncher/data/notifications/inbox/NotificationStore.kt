package dev.sebesta.dastlauncher.data.notifications.inbox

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

    fun replace(notification: IncomingNotification) = synchronized(lock) {
        memory.ingest(notification, ownPackageName)
    }

    fun remove(key: String) = synchronized(lock) {
        memory.remove(key)
    }

    fun find(key: String): IncomingNotification? = synchronized(lock) {
        memory.find(key)
    }

    fun onOpened(key: String): Boolean = synchronized(lock) {
        memory.onOpened(key)
    }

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
