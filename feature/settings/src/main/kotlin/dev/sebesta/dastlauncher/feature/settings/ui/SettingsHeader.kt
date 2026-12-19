package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastTopAppBar
import dev.sebesta.dastlauncher.core.designsystem.component.DastTopAppBarScroll
import dev.sebesta.dastlauncher.core.designsystem.component.rememberDastTopAppBarScroll
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The title of a settings page, with the way back to the root on every page but the root: Material's small top
 * app bar, which takes its scrolled colour while the page's content is under it ([scroll]).
 */
@Composable
internal fun SettingsHeader(
    title: String,
    scroll: DastTopAppBarScroll,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    DastTopAppBar(title = title, scroll = scroll, modifier = modifier, onBack = onBack)
}

@Preview(widthDp = 360)
@Composable
private fun SettingsHeaderPreview() {
    DastLauncherTheme {
        SettingsHeader(title = stringResource(R.string.settings_title), scroll = rememberDastTopAppBarScroll())
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsHeaderWithBackPreview() {
    DastLauncherTheme {
        SettingsHeader(
            title = stringResource(R.string.settings_section_appearance),
            scroll = rememberDastTopAppBarScroll(),
            onBack = {},
        )
    }
}
