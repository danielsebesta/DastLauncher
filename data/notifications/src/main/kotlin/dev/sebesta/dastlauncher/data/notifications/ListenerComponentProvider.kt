package dev.sebesta.dastlauncher.data.notifications

import android.content.ComponentName

/**
 * The notification listener's component.
 *
 * `MediaSessionManager` only hands active sessions to an app whose notification listener is enabled, and it wants that
 * listener's component to authorise the call (spec §2.6), so the media side reads it from here instead of naming the
 * service itself.
 */
interface ListenerComponentProvider {
    val component: ComponentName
}
