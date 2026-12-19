package dev.sebesta.dastlauncher.core.gestures

sealed interface HomePressResult {
    data object ReturnToHomeClosingSettings : HomePressResult

    data object CloseOverlaysToHome : HomePressResult

    data object ShowHomeAtRest : HomePressResult

    data object RunHomeWhileHomeBinding : HomePressResult

    data object IgnoredWithinDebounce : HomePressResult
}
