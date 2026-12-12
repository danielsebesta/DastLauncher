package dev.sebesta.dastlauncher.core.onboarding

/** What the host should show. Steps without copy of ours are ids; screens carry [OnboardingStringId]s. */
enum class OnboardingStep {
    Welcome,
    HomeRoleRequest,
    DefaultHomeApp,
    Browsing,
    Ready,
    PickFavourites,
    RestoreBackup,
    FilePicker,
    Home,
    Settings,
}
