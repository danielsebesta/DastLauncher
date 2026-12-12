package dev.sebesta.dastlauncher.core.gestures

/** How Home should react. Only [RunHomeWhileHomeBinding] consults the binding map. */
sealed interface HomePressResult {
    data object ReturnToHomeClosingSettings : HomePressResult

    data object CloseOverlaysToHome : HomePressResult

    data object ShowHomeAtRest : HomePressResult

    data object RunHomeWhileHomeBinding : HomePressResult

    data object IgnoredWithinDebounce : HomePressResult
}
