package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction

internal sealed interface TapActionChoice {
    data class Fixed(val action: GlanceTapAction) : TapActionChoice

    data object OpenApp : TapActionChoice
}
