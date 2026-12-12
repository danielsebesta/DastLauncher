package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

internal data class EditRequest(
    val name: String,
    val placeholder: String,
    val iconLabel: String,
    val profile: ProfileKind,
    val profileLabel: String? = null,
    val hasCustomIcon: Boolean = false,
    val canChangeIcon: Boolean = true,
    val allowResetName: Boolean = true,
    val maxLength: Int = PopupMetrics.MAX_NAME_LENGTH,
)
