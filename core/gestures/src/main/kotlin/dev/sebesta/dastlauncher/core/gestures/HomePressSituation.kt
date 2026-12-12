package dev.sebesta.dastlauncher.core.gestures

/** What was on screen when Home was pressed, for the priority in the gestures spec rule 13. */
enum class HomePressSituation {
    SettingsOrOnboardingOpen,
    OverlayOpen,
    HomeAtRestAlreadyInFront,
    ReturningFromElsewhere,
}
