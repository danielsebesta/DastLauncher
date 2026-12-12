package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Everything the Home media card needs to render. The caller supplies decoded local artwork only; never http(s) URIs.
 */
data class MediaCardState(
    val motion: MediaCardMotion = MediaCardMotion.Stable,
    val title: String,
    val artist: String,
    /** When true, [albumArt] is shown; when false, the artwork slot is omitted (settings). */
    val showAlbumArt: Boolean,
    /** Local bitmap from session metadata; only read when [showAlbumArt] is true. */
    val albumArt: ImageBitmap?,
    val progress: MediaCardProgress?,
    val transport: MediaCardTransport,
    /** Compact switcher label such as `"1/2"` when two or more sessions qualify; null when alone. */
    val sessionSwitcherLabel: String?,
    /** App label used for `"Open …"` TalkBack on the title and artwork. */
    val sessionAppLabel: String,
)
