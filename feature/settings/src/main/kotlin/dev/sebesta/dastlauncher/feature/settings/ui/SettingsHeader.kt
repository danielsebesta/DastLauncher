package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastTopAppBar
import dev.sebesta.dastlauncher.core.designsystem.component.DastTopAppBarScroll
import dev.sebesta.dastlauncher.core.designsystem.component.rememberDastTopAppBarScroll
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun SettingsHeader(
    title: String,
    scroll: DastTopAppBarScroll,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onUndoAppearance: (() -> Unit)? = null,
) {
    DastTopAppBar(title = title, scroll = scroll, modifier = modifier, onBack = onBack) {
        if (onUndoAppearance != null) {
            IconButton(onClick = onUndoAppearance) {
                Icon(Icons.AutoMirrored.Outlined.Undo, stringResource(R.string.settings_undo_appearance))
            }
        }
    }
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
            title = stringResource(R.string.settings_section_theme),
            scroll = rememberDastTopAppBarScroll(),
            onBack = {},
            onUndoAppearance = {},
        )
    }
}
