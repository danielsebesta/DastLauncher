package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsLink
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/** Version, app info, the way back to another launcher, changelog, licence and source (settings spec rule 25). */
@Composable
internal fun AboutSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.Version) {
                SettingsInfoRow(title = stringResource(R.string.settings_about_version), value = state.appVersion)
            }
            setting(SearchableSetting.AppInfo) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_app_info),
                    onClick = { onEvent(SettingsEvent.OpenAppInfoRequested) },
                )
            }
            setting(SearchableSetting.DefaultLauncher) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_default_launcher),
                    summary = stringResource(R.string.settings_about_default_launcher_summary),
                    onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
                )
            }
            setting(SearchableSetting.Changelog) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_changelog),
                    onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Changelog)) },
                )
            }
            setting(SearchableSetting.Licence) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_licence),
                    summary = stringResource(R.string.settings_about_licence_summary),
                    onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Licence)) },
                )
            }
            setting(SearchableSetting.SourceCode) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_source),
                    onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.SourceCode)) },
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AboutSettingsPagePreview() {
    DastLauncherTheme {
        AboutSettingsPage(state = SettingsUiState(appVersion = "0.1.0", isLoading = false), onEvent = {})
    }
}
