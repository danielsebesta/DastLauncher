package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion

/** The media card as Home holds it: the session data plus the motion the last change calls for. */
data class HomeMediaCard(
    val content: MediaCardContent,
    val motion: MediaCardMotion,
)
