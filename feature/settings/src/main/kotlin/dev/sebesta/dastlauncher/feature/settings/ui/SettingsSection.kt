package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.ui.graphics.vector.ImageVector
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import androidx.compose.material.icons.Icons as MaterialIcons

internal enum class SettingsSection(
    val icon: ImageVector,
    val page: SettingsPage? = null,
    val action: SearchableSetting? = null,
    @param:StringRes val summary: Int? = null,
) {
    Theme(MaterialIcons.Outlined.Palette, SettingsPage.Theme),
    Icons(MaterialIcons.Outlined.Category, SettingsPage.Icons),
    Text(MaterialIcons.Outlined.TextFields, SettingsPage.Text),
    Home(MaterialIcons.Outlined.Home, SettingsPage.Home),
    Rail(MaterialIcons.Outlined.SortByAlpha, SettingsPage.Rail),
    Glance(MaterialIcons.Outlined.AccessTime, SettingsPage.Glance),
    DastButton(MaterialIcons.Outlined.TouchApp, SettingsPage.DastButton),
    Modes(MaterialIcons.Outlined.Layers, SettingsPage.Modes),
    Notifications(MaterialIcons.Outlined.Notifications, SettingsPage.Notifications),
    Gestures(MaterialIcons.Outlined.Gesture, SettingsPage.Gestures),
    Search(MaterialIcons.Outlined.Search, SettingsPage.Search),
    Backup(MaterialIcons.Outlined.Backup, SettingsPage.Backup, summary = R.string.settings_backup_row_summary),
    Guide(
        MaterialIcons.Outlined.Explore,
        action = SearchableSetting.SetupGuide,
        summary = R.string.settings_guide_summary,
    ),
    Privacy(MaterialIcons.Outlined.Lock, SettingsPage.Privacy, summary = R.string.settings_private_space_title),
    WhatsNew(MaterialIcons.Outlined.NewReleases, action = SearchableSetting.Changelog),
    Restart(
        MaterialIcons.Outlined.RestartAlt,
        action = SearchableSetting.Restart,
        summary = R.string.settings_restart_summary,
    ),
    About(MaterialIcons.Outlined.Info, SettingsPage.About, summary = R.string.settings_about_row_summary),
    ;

    @get:StringRes
    val title: Int
        get() = page?.title ?: checkNotNull(action).title
}
