package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.data.settings.DastButtonAction

internal sealed interface DastButtonChoice {
    data class Fixed(val action: DastButtonAction) : DastButtonChoice

    data object App : DastButtonChoice
}
