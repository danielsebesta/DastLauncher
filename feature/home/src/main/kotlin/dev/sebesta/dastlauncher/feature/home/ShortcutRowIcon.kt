package dev.sebesta.dastlauncher.feature.home

import android.graphics.Bitmap

data class ShortcutRowIcon(
    val bitmap: Bitmap,
    val themed: Boolean,
    val needsPlate: Boolean = !themed,
    val maskable: Boolean = false,
)
