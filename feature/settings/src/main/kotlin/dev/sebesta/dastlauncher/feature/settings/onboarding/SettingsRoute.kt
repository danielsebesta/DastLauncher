package dev.sebesta.dastlauncher.feature.settings.onboarding

/**
 * Routes that always open settings. [label] is set when the spec names the visible words;
 * the gear is the system's own control, so it has a route id and no copy of ours.
 */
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
