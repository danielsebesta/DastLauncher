package dev.sebesta.dastlauncher.data.media

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.media.MediaTrackIdentity
import dev.sebesta.dastlauncher.core.media.MediaTransportButtons

/**
 * Everything the Home media card needs to draw, resolved from the chosen session (spec 2.6). Artwork is a bitmap
 * the session already decoded; nothing here was fetched over the network.
 */
data class MediaCardContent(
    val packageName: String,
    /** App label for `"Open …"` TalkBack and as a fallback when the track has no title. */
    val appLabel: String,
    val title: String,
    val artist: String,
    /** Identity used to detect a track change for motion and for the local-hide rule. */
    val track: MediaTrackIdentity,
    val artwork: Bitmap?,
    val positionMs: Long,
    val durationMs: Long,
    val seekable: Boolean,
    val transport: MediaTransportButtons,
    /** Zero-based position among the qualifying sessions; null when only one qualifies. */
    val switcherIndex: Int?,
    /** How many sessions qualify for the switcher label; the label shows only when this is at least 2. */
    val switcherCount: Int,
)
