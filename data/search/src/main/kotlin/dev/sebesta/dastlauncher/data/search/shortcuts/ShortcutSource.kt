package dev.sebesta.dastlauncher.data.search.shortcuts

internal interface ShortcutSource {
    fun isHost(): Boolean

    fun read(packageName: String, profileSerial: Long): List<ShortcutRecord>
}
