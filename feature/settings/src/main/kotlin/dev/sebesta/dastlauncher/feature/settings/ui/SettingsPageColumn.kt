package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The scrolling body of a settings page. A page holds a handful of groups, so all of them are composed: a search
 * result can then scroll to any row.
 */
@Composable
internal fun SettingsPageColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scroll = rememberScrollState()
    val page = remember(scroll) { SettingsPageScroll(scroll) }
    CompositionLocalProvider(LocalSettingsPageScroll provides page) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .onGloballyPositioned { page.viewportTop = it.positionInRoot().y }
                .verticalScroll(scroll),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            content = content,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsPageColumnPreview() {
    DastLauncherTheme {
        SettingsPageColumn {
            SectionHeader(stringResource(R.string.appearance_group_theme), backdrop = Backdrop.Surface)
        }
    }
}
