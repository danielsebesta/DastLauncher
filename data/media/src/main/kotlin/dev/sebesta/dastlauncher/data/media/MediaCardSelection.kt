package dev.sebesta.dastlauncher.data.media

internal data class MediaCardSelection(
    val visibleSession: MediaSessionSnapshot?,
    val transport: MediaTransportButtons?,
    val switcherIndex: Int?,
    val qualifyingKeys: List<String> = emptyList(),
)
