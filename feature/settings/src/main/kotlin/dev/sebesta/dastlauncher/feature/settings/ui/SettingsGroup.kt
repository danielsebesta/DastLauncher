package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * A heading over its card group, the one shape every settings page and the root use. The heading hugs its group:
 * the page's own spacing separates one group from the next, so the eye reads heading and cards as a unit.
 */
@Composable
internal fun SettingsGroup(
    heading: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(modifier = modifier) {
        SectionHeader(text = heading, backdrop = Backdrop.Surface, minHeight = Sizes.SectionHeaderCompact)
        content()
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsGroupPreview() {
    DastLauncherTheme {
        SettingsGroup(heading = stringResource(R.string.appearance_group_theme)) {
            SettingsCardGroup {
                setting(SearchableSetting.Version) {
                    SettingsInfoRow(title = stringResource(SearchableSetting.Version.title), value = "0.1.0")
                }
            }
        }
    }
}
