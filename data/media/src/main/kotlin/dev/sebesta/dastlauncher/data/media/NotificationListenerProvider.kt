package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName

/**
 * The app's enabled `NotificationListenerService` component, which `MediaSessionManager` authorises media access
 * through (spec 2.6 rule 25). Returns null while the app declares no listener or notification access is off; the
 * notifications milestone binds the real implementation.
 */
fun interface NotificationListenerProvider {
    fun listenerComponent(): ComponentName?
}
