package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsInfoRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun SettingsCardGroup(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: SettingsCardGroupScope.() -> Unit,
) {
    SegmentedCardGroup(
        modifier = modifier.padding(horizontal = Spacing.Large),
        containerColor = containerColor,
    ) {
        IndexedRows(this).content()
    }
}

internal fun <T : Any> LazyListScope.settingsCardItems(
    items: List<T>,
    key: (T) -> Any,
    content: @Composable (T) -> Unit,
) {
    itemsIndexed(items, key = { _, item -> key(item) }) { index, item ->
        SegmentedCardRow(
            index = index,
            count = items.size,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            content(item)
        }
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
