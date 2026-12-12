package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName
import android.content.Context
import android.media.session.MediaSessionManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@dagger.Reusable
internal class MediaSessionManagerGateway @Inject constructor(
    @ApplicationContext context: Context,
) : MediaSessionGateway {
    private val manager = context.getSystemService(MediaSessionManager::class.java)

    override fun controllers(listener: ComponentName): List<SessionController> =
        manager.getActiveSessions(listener).map { AndroidSessionController(it) }

    override fun watch(listener: ComponentName, onChanged: () -> Unit): AutoCloseable {
        val callback = MediaSessionManager.OnActiveSessionsChangedListener { onChanged() }
        manager.addOnActiveSessionsChangedListener(callback, listener)
        return AutoCloseable { manager.removeOnActiveSessionsChangedListener(callback) }
    }
}
