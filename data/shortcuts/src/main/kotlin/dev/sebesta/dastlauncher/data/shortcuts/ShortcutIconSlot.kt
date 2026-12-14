package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap

/** A read icon, or the knowledge that the shortcut has none, so an app without icons is not asked again. */
internal class ShortcutIconSlot(val bitmap: Bitmap?) {
    /** An empty slot still costs an entry, so a flood of icon-less shortcuts cannot grow the map without limit. */
    val byteCount: Int
        get() = bitmap?.allocationByteCount ?: EMPTY_SLOT_BYTES

    private companion object {
        const val EMPTY_SLOT_BYTES = 64
    }
}
