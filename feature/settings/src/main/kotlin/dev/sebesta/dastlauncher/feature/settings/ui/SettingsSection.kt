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
    @param:StringRes val summary: Int,
    val page: SettingsPage? = null,
    val action: SearchableSetting? = null,
) {
    Theme(MaterialIcons.Outlined.Palette, R.string.settings_root_theme, SettingsPage.Theme),
    Icons(MaterialIcons.Outlined.Category, R.string.settings_root_icons, SettingsPage.Icons),
    Text(MaterialIcons.Outlined.TextFields, R.string.settings_root_text, SettingsPage.Text),
    Home(MaterialIcons.Outlined.Home, R.string.settings_root_home, SettingsPage.Home),
    Rail(MaterialIcons.Outlined.SortByAlpha, R.string.settings_root_rail, SettingsPage.Rail),
    Glance(MaterialIcons.Outlined.AccessTime, R.string.settings_root_glance, SettingsPage.Glance),
    DastButton(MaterialIcons.Outlined.TouchApp, R.string.settings_root_dast_button, SettingsPage.DastButton),
    Modes(MaterialIcons.Outlined.Layers, R.string.settings_root_modes, SettingsPage.Modes),
    Notifications(
        MaterialIcons.Outlined.Notifications,
        R.string.settings_root_notifications,
        SettingsPage.Notifications,
    ),
    Gestures(MaterialIcons.Outlined.Gesture, R.string.settings_root_gestures, SettingsPage.Gestures),
    Search(MaterialIcons.Outlined.Search, R.string.settings_root_search, SettingsPage.Search),
    Backup(MaterialIcons.Outlined.Backup, R.string.settings_root_backup, SettingsPage.Backup),
    Guide(MaterialIcons.Outlined.Explore, R.string.settings_root_guide, action = SearchableSetting.SetupGuide),
    Privacy(MaterialIcons.Outlined.Lock, R.string.settings_private_space_title, SettingsPage.Privacy),
    WhatsNew(
        MaterialIcons.Outlined.NewReleases,
        R.string.settings_root_whats_new,
        action = SearchableSetting.Changelog,
    ),
    Restart(MaterialIcons.Outlined.RestartAlt, R.string.settings_root_restart, action = SearchableSetting.Restart),
    About(MaterialIcons.Outlined.Info, R.string.settings_root_about, SettingsPage.About),
    ;

    @get:StringRes
    val title: Int
        get() = page?.title ?: checkNotNull(action).title
}
