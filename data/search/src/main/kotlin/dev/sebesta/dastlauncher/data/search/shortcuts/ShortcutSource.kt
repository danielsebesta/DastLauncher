package dev.sebesta.dastlauncher.data.search.shortcuts

/**
 * Reads the shortcuts of other apps. That needs the home role, which the reference calls the shortcut host permission
 * (section 6 of the spec), so [isHost] is asked before any read.
 */
internal interface ShortcutSource {
    /** Whether DastLauncher may read shortcuts at all: it holds the home role. */
    fun isHost(): Boolean

    /** The dynamic, manifest and pinned shortcuts of one app in one profile; empty when it cannot be read. */
    fun read(packageName: String, profileSerial: Long): List<ShortcutRecord>
}
