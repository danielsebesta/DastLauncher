package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/** Every section of settings, in the order of settings spec rule 25. */
@Composable
internal fun SettingsRootList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val comingSoon = stringResource(R.string.settings_coming_soon)
    LazyColumn(modifier = modifier) {
        items(SettingsSection.entries, key = { it.name }) { section ->
            val page = section.page
            SettingsNavigationRow(
                title = stringResource(section.title),
                onClick = { page?.let { onEvent(SettingsEvent.PageOpened(it)) } },
                summary = if (page == null) comingSoon else null,
                enabled = page != null && !state.isLoading,
                showChevron = page != null,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsRootListPreview() {
    DastLauncherTheme {
        SettingsRootList(state = SettingsUiState(isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsRootListLoadingPreview() {
    DastLauncherTheme {
        SettingsRootList(state = SettingsUiState(), onEvent = {})
    }
}
