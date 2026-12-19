package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.GestureAction

sealed interface HomePressDecision {
    data object CloseSettings : HomePressDecision

    data object CloseOverlays : HomePressDecision

    data object ShowHomeAtRest : HomePressDecision

    data class Run(val action: GestureAction) : HomePressDecision
}
