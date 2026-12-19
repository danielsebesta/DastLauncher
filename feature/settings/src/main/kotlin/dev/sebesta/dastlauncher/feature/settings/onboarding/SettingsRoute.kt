package dev.sebesta.dastlauncher.feature.settings.onboarding

internal enum class SettingsRoute {
    AppListRow,
    SearchResult,
    Gear,
    HomeMenu,
    ;

    val label: OnboardingStringId?
        get() = when (this) {
            AppListRow, HomeMenu -> OnboardingStringId.SettingsLabel
            SearchResult -> OnboardingStringId.DastLauncherSettings
            Gear -> null
        }
}
