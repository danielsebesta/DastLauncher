package dev.sebesta.dastlauncher.data.media

import android.content.ComponentName

internal interface MediaSessionGateway {
    fun controllers(listener: ComponentName): List<SessionController>

    fun watch(listener: ComponentName, onChanged: () -> Unit): AutoCloseable
}
