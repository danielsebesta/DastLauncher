package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.media.MediaCardContent
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardMotion

@Immutable
data class HomeMediaCard(
    val content: MediaCardContent,
    val motion: MediaCardMotion,
)
