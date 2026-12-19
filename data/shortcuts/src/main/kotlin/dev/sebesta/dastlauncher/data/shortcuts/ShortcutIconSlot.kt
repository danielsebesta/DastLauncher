package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap

internal class ShortcutIconSlot(val bitmap: Bitmap?) {
    val byteCount: Int
        get() = bitmap?.allocationByteCount ?: EMPTY_SLOT_BYTES

    private companion object {
        const val EMPTY_SLOT_BYTES = 64
    }
}
