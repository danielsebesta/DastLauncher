package dev.sebesta.dastlauncher.feature.settings.preview

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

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

    val about = SettingsUiState(page = SettingsPage.About, appVersion = "0.1.0", isLoading = false)
}
