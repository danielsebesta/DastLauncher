package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.data.settings.DastButtonAction

/** A choice in the Dast Button picker: a fixed action, or the app picker behind "An app". */
internal sealed interface DastButtonChoice {
    data class Fixed(val action: DastButtonAction) : DastButtonChoice

    data object App : DastButtonChoice
}
