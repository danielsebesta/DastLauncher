package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsLink
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/** Version, app info, the way back to another launcher, changelog, licence and source (settings spec rule 25). */
@Composable
internal fun AboutSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        item(key = "about-group") {
            SegmentedCardGroup {
                item {
                    SettingsInfoRow(title = stringResource(R.string.settings_about_version), value = state.appVersion)
                }
                item {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_about_app_info),
                        onClick = { onEvent(SettingsEvent.OpenAppInfoRequested) },
                    )
                }
                item {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_about_default_launcher),
                        summary = stringResource(R.string.settings_about_default_launcher_summary),
                        onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
                    )
                }
                item {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_about_changelog),
                        onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Changelog)) },
                    )
                }
                item {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_about_licence),
                        summary = stringResource(R.string.settings_about_licence_summary),
                        onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.Licence)) },
                    )
                }
                item {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_about_source),
                        onClick = { onEvent(SettingsEvent.OpenLinkRequested(SettingsLink.SourceCode)) },
                    )
                }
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
