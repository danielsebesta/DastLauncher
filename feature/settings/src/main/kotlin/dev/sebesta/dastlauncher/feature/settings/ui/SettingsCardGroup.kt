package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * The card group of every settings page, inset so the cards line up with the section headers. The inset lives here
 * because [SegmentedCardGroup] is also used edge to edge inside bottom sheets.
 */
@Composable
internal fun SettingsCardGroup(
    modifier: Modifier = Modifier,
    content: SettingsCardGroupScope.() -> Unit,
) {
    SegmentedCardGroup(modifier = modifier.padding(horizontal = Spacing.Large)) {
        IndexedRows(this).content()
    }
}

private class IndexedRows(private val group: SegmentedCardGroupScope) : SettingsCardGroupScope {
    override fun setting(entry: SearchableSetting, content: @Composable () -> Unit) {
        group.item { SettingAnchor(entry, content) }
    }

    override fun unindexed(content: @Composable () -> Unit) {
        group.item(content = content)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsCardGroupPreview() {
    DastLauncherTheme {
        SettingsCardGroup {
            setting(SearchableSetting.Version) {
                SettingsInfoRow(title = stringResource(SearchableSetting.Version.title), value = "0.1.0")
            }
        }
    }
}
