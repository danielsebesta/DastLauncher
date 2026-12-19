package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.graphics.ImageBitmap

data class MediaCardState(
    val motion: MediaCardMotion = MediaCardMotion.Stable,
    val title: String,
    val artist: String,
    val showAlbumArt: Boolean,
    val albumArt: ImageBitmap?,
    val progress: MediaCardProgress?,
    val transport: MediaCardTransport,
    val sessionSwitcherLabel: String?,
    val sessionAppLabel: String,
)
