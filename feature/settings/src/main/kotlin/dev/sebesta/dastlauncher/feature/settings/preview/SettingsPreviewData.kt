package dev.sebesta.dastlauncher.feature.settings.preview

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/** The states previews and screenshot tests draw. */
internal object SettingsPreviewData {
    val root = SettingsUiState(isLoading = false)

    val appearance = SettingsUiState(
        page = SettingsPage.Appearance,
        appearance = AppearanceSettings(
            theme = ThemeMode.PureBlack,
            accent = AccentSource.Preset("Teal"),
            homeDimPercent = 30,
            iconShape = AppIconShape.Circle,
        ),
        isLoading = false,
    )

    val themes = SettingsUiState(page = SettingsPage.Themes, isLoading = false)

    val iconPacks = SettingsUiState(
        page = SettingsPage.IconPacks,
        installedIconPacks = listOf(
            InstalledIconPackOption("org.example.basic", "Basic icons", themed = false),
            InstalledIconPackOption("org.example.themed", "Themed icons", themed = true),
        ),
        isLoading = false,
    )

    val home = SettingsUiState(
        page = SettingsPage.Home,
        home = HomeSettings(thumbSide = ThumbSide.Left, showFavouriteLabels = false),
        isHomeApp = false,
        isLoading = false,
    )

    val search = SettingsUiState(
        page = SettingsPage.Search,
        webEngineId = "seznam",
        isLoading = false,
    )

    val notifications = SettingsUiState(
        page = SettingsPage.Notifications,
        notificationAccessGranted = false,
        respectDoNotDisturb = true,
        isLoading = false,
    )

    val notificationsSummaryOn = notifications.copy(
        notificationAccessGranted = true,
        summarySchedule = SummarySchedule(enabled = true),
    )

    val gestures = SettingsUiState(
        page = SettingsPage.Gestures,
        gestures = GestureBindings.Defaults,
        gestureAppOptions = listOf(
            GestureAppOption(
                packageName = "com.example.maps",
                activityName = "com.example.maps.Main",
                profileSerial = 0,
                label = "Maps",
                profile = BoundAppProfile.Personal,
            ),
            GestureAppOption(
                packageName = "com.example.camera",
                activityName = "com.example.camera.Main",
                profileSerial = 0,
                label = "Camera",
                profile = BoundAppProfile.Personal,
            ),
        ),
        lockServiceEnabled = false,
        isLoading = false,
    )

    val privacy = SettingsUiState(
        page = SettingsPage.Privacy,
        home = HomeSettings(privateSpaceHideWhenLocked = true),
        isHomeApp = false,
        privateSpaceSupported = true,
        privateSpaceHideSwitchShown = true,
        isLoading = false,
    )

    val about = SettingsUiState(page = SettingsPage.About, appVersion = "0.1.0", isLoading = false)

    val searchResults = SettingsUiState(
        searchQuery = "icon",
        searchResults = listOf(
            SearchableSetting.ThemedIcons,
            SearchableSetting.IconShape,
            SearchableSetting.IconPack,
            SearchableSetting.IconsMaterialYou,
            SearchableSetting.UnknownAppOwnIcon,
        ),
        isLoading = false,
    )

    val searchNoResults = SettingsUiState(searchQuery = "bluetooth", isLoading = false)
}
