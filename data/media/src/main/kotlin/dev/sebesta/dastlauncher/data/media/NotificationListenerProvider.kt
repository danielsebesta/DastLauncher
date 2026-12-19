package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName

fun interface NotificationListenerProvider {
    fun listenerComponent(): ComponentName?
}
