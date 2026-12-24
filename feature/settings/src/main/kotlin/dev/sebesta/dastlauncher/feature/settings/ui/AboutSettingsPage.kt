package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastLogo
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsLink
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun AboutSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsPageColumn(modifier = modifier) {
        AboutBrandHeader()
        SettingsCardGroup {
            setting(SearchableSetting.Version) {
                SettingsInfoRow(title = stringResource(R.string.settings_about_version), value = state.appVersion)
            }
            setting(SearchableSetting.Changelog) {
                SettingsNavigationRow(
                    title = stringResource(R.string.whats_new_title),
                    onClick = { onEvent(SettingsEvent.WhatsNewRequested) },
                )
            }
            setting(SearchableSetting.Wallpapers) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_wallpapers),
                    summary = stringResource(R.string.settings_about_wallpapers_summary),
                    onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Wallpapers)) },
                )
            }
            setting(SearchableSetting.Restart) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_restart_title),
                    summary = stringResource(R.string.settings_restart_summary),
                    onClick = { onEvent(SettingsEvent.RestartRequested) },
                )
            }
            setting(SearchableSetting.AppInfo) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_about_app_info),
                    onClick = { onEvent(SettingsEvent.OpenAppInfoRequested) },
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

@Composable
private fun AboutBrandHeader(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = Spacing.Large),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        DastLogo()
        Text(
            text = stringResource(R.string.onboarding_welcome_name),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun AboutSettingsPagePreview() {
    DastLauncherTheme {
        AboutSettingsPage(state = SettingsUiState(appVersion = "0.1.0", isLoading = false), onEvent = {})
    }
}
