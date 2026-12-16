package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * The "Profiles and privacy" section (settings spec rule 25). Today it holds only the Private space rows,
 * which exist on every Android 15+ device so they reveal nothing (app index spec rule 48): the explanation of
 * the home-role requirement and, on Android 15 only, the hide-when-locked switch (rule 54 — Android 16+
 * follows the system's own setting).
 */
@Composable
internal fun PrivacySettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPrivateSpaceExplanation by rememberSaveable { mutableStateOf(false) }
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        if (state.privateSpaceSupported) {
            SettingsGroup(stringResource(R.string.settings_privacy_group_profiles)) {
                SettingsCardGroup {
                    setting(SearchableSetting.PrivateSpace) {
                        SettingsNavigationRow(
                            title = stringResource(R.string.settings_private_space_title),
                            summary = stringResource(
                                if (state.isHomeApp) {
                                    R.string.settings_private_space_summary
                                } else {
                                    R.string.settings_private_space_needs_home
                                },
                            ),
                            onClick = { showPrivateSpaceExplanation = true },
                            enabled = enabled,
                        )
                    }
                    if (state.privateSpaceHideSwitchShown) {
                        setting(SearchableSetting.PrivateSpaceHideWhenLocked) {
                            SettingsSwitchRow(
                                title = stringResource(R.string.settings_private_space_hide_title),
                                summary = stringResource(R.string.settings_private_space_hide_summary),
                                checked = state.home.privateSpaceHideWhenLocked,
                                onCheckedChange = {
                                    onEvent(SettingsEvent.PrivateSpaceHideWhenLockedChanged(it))
                                },
                                enabled = enabled,
                            )
                        }
                    }
                }
            }
        }
    }
    if (showPrivateSpaceExplanation) {
        ExplanationSheet(onDismiss = { showPrivateSpaceExplanation = false }) {
            PrivateSpaceExplanation(
                isHomeApp = state.isHomeApp,
                onSetHome = {
                    showPrivateSpaceExplanation = false
                    onEvent(SettingsEvent.OpenHomeSettingsRequested)
                },
                onDismiss = { showPrivateSpaceExplanation = false },
            )
        }
    }
}

/**
 * The Private space explanation inside [ExplanationSheet]: what the space is, and — while DastLauncher is not
 * the home app — the way to the system page that makes it one (app index spec rule 48).
 */
@Composable
private fun PrivateSpaceExplanation(
    isHomeApp: Boolean,
    onSetHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Text(
            text = stringResource(R.string.settings_private_space_title),
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(
                if (isHomeApp) {
                    R.string.settings_private_space_sheet_body
                } else {
                    R.string.settings_private_space_sheet_needs_home_body
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.End),
        ) {
            if (!isHomeApp) {
                TextButton(onClick = onDismiss) {
                    Text(text = stringResource(R.string.settings_private_space_sheet_not_now))
                }
            }
            Button(onClick = if (isHomeApp) onDismiss else onSetHome) {
                Text(
                    text = stringResource(
                        if (isHomeApp) {
                            R.string.settings_private_space_sheet_got_it
                        } else {
                            R.string.onboarding_welcome_set_as_home
                        },
                    ),
                )
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun PrivacySettingsPagePreview() {
    DastLauncherTheme { PrivacySettingsPage(state = SettingsPreviewData.privacy, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun PrivacySettingsPageHomeAppPreview() {
    DastLauncherTheme {
        PrivacySettingsPage(
            state = SettingsPreviewData.privacy.copy(isHomeApp = true),
            onEvent = {},
        )
    }
}
