package dev.sebesta.dastlauncher.feature.settings.whatsnew

import androidx.compose.runtime.Immutable

@Immutable
internal data class WhatsNewState(
    val versionName: String,
    val latest: List<ChangelogBlock> = emptyList(),
    val earlier: List<ChangelogBlock> = emptyList(),
)
