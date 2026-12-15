package dev.sebesta.dastlauncher.feature.settings.ui

import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction

/** What a glance tap picker row resolves to: a named action, or the app picker behind "Open an app". */
internal sealed interface TapActionChoice {
    data class Fixed(val action: GlanceTapAction) : TapActionChoice

    data object OpenApp : TapActionChoice
}
