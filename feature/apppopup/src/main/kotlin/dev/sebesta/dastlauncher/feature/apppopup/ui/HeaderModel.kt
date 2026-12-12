package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.logic.HeaderTag

internal data class HeaderModel(
    val title: String,
    val subtitle: String? = null,
    val profile: ProfileKind = ProfileKind.Personal,
    val profileLabel: String? = null,
    val tags: List<HeaderTag> = emptyList(),
)
