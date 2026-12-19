package dev.sebesta.dastlauncher.feature.home

import android.graphics.Bitmap

/**
 * A shortcut row's icon, resolved: the picture and whether it is a themed glyph. A glyph is a white
 * mask the row tints on the themed plate, exactly as an app row's glyph; a colour icon sits on its
 * plate untinted. The two must never be confused, so they travel together instead of as a bare bitmap
 * whose meaning the row would have to guess from a setting it cannot see.
 */
data class ShortcutRowIcon(
    val bitmap: Bitmap,
    val themed: Boolean,
)
