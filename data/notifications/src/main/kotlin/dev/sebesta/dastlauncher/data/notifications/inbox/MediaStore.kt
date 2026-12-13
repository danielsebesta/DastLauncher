package dev.sebesta.dastlauncher.data.notifications.inbox

/**
 * In-memory media card.
 * Remote artwork URLs are dropped on the way in, and [revokeAccess] forgets every session.
 */
internal class MediaStore(
    private val nowMillis: () -> Long = System::currentTimeMillis,
    settings: MediaSettings = MediaSettings(),
) {
    private val lock = Any()
    private val memory = MediaMemory(settings)

    fun updateSettings(settings: MediaSettings) = synchronized(lock) {
        memory.settings = settings
    }

    fun appear(session: IncomingMediaSession) = synchronized(lock) {
        memory.upsert(session, nowMillis())
    }

    fun update(session: IncomingMediaSession) = synchronized(lock) {
        memory.upsert(session, nowMillis())
    }

    fun clear(sessionId: String) = synchronized(lock) {
        memory.clear(sessionId)
    }

    /** Hides the card for this session without changing playback. */
    fun hide(sessionId: String) = synchronized(lock) {
        memory.hide(sessionId)
    }

    /** Drops sessions for a paused work profile or a locked Private Space. */
    fun setProfileAvailable(profileId: String, available: Boolean) = synchronized(lock) {
        memory.setProfileAvailable(profileId, available)
    }

    fun revokeAccess() = synchronized(lock) {
        memory.clearAll()
    }

    fun snapshot(): MediaSnapshot {
        val now = nowMillis()
        val view = synchronized(lock) { memory.view() }
        return projectMedia(view.records, view.settings, now)
    }
}
