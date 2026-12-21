package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap

data class MediaCardContent(
    val packageName: String,
    val appLabel: String,
    val title: String,
    val artist: String,
    val track: MediaTrackIdentity,
    val artwork: Bitmap?,
    val positionMs: Long,
    val durationMs: Long,
    val transport: MediaTransportButtons,
)
