package dev.sebesta.dastlauncher.feature.settings.onboarding

/** Resource ids for copy the spec names. The host maps these to string resources. */
internal enum class OnboardingStringId {
    WelcomeName,
    WelcomePurpose,
    WelcomeNoInternetNoAccount,
    ThumbSideLeft,
    ThumbSideRight,
    SetAsHomeScreen,
    LookAroundFirst,
    LaterFromSettingsHome,
    NotHomeCard,
    SetAsHome,
    NotNow,
    ReadyTitle,
    PickFavourites,
    RestoreFromBackup,
    StartEmpty,
    HomeScreenApp,
    NeedsAttentionNotHome,
    ShortcutsWhenHome,
    PrivateSpaceNeedsHome,
    SettingsLabel,
    DastLauncherSettings,
}

internal fun stringIdsFor(state: OnboardingState): List<OnboardingStringId> = when (state.step) {
    OnboardingStep.Welcome -> welcomeText(state.context.role.laterFromSettings)

    OnboardingStep.Browsing -> browsingText(state.context.notHomeCardVisible)

    OnboardingStep.Ready -> readyText()

    OnboardingStep.Settings -> settingsText(state.context.role.holdsHomeRole)

    OnboardingStep.HomeRoleRequest,
    OnboardingStep.DefaultHomeApp,
    OnboardingStep.PickFavourites,
    OnboardingStep.RestoreBackup,
    OnboardingStep.FilePicker,
    OnboardingStep.Home,
    -> emptyList()
}

private fun welcomeText(laterFromSettings: Boolean): List<OnboardingStringId> = buildList {
    add(OnboardingStringId.WelcomeName)
    add(OnboardingStringId.WelcomePurpose)
    add(OnboardingStringId.WelcomeNoInternetNoAccount)
    add(OnboardingStringId.ThumbSideLeft)
    add(OnboardingStringId.ThumbSideRight)
    add(OnboardingStringId.SetAsHomeScreen)
    add(OnboardingStringId.LookAroundFirst)
    if (laterFromSettings) add(OnboardingStringId.LaterFromSettingsHome)
}

private fun browsingText(cardVisible: Boolean): List<OnboardingStringId> = buildList {
    if (cardVisible) {
        add(OnboardingStringId.NotHomeCard)
        add(OnboardingStringId.NotNow)
    }
    add(OnboardingStringId.ShortcutsWhenHome)
    add(OnboardingStringId.SetAsHome)
}

private fun readyText(): List<OnboardingStringId> = listOf(
    OnboardingStringId.ReadyTitle,
    OnboardingStringId.PickFavourites,
    OnboardingStringId.RestoreFromBackup,
    OnboardingStringId.StartEmpty,
)

private fun settingsText(holdsHomeRole: Boolean): List<OnboardingStringId> = buildList {
    if (!holdsHomeRole) {
        add(OnboardingStringId.NeedsAttentionNotHome)
        add(OnboardingStringId.PrivateSpaceNeedsHome)
    }
    add(OnboardingStringId.HomeScreenApp)
}
