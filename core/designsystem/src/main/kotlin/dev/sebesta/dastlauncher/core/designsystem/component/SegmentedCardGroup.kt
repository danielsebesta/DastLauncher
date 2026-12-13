package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * A vertical group of segmented cards separated by [Spacing.SegmentedGap] (2 dp), where each row is clipped
 * to [segmentedCardShape] (20 dp outer corners, 4 dp inner seams) and filled with [containerColor]
 * (`surfaceContainerHigh` by default).
 *
 * API choice: a `LazyListScope`-style DSL (`item { ... }` / `items(...)`) so callers in settings root,
 * Appearance groups (where some rows are conditional), and bottom-sheet sections can list rows fluently
 * without manually tracking `index` and `count`. For virtualized `LazyColumn` lists, use [SegmentedCardRow]
 * inside `itemsIndexed` with `Arrangement.spacedBy(Spacing.SegmentedGap)`.
 *
 * Rows inside keep their own transparent background and minimum 48 dp touch target; the group supplies the
 * shape, clip, and `surfaceContainerHigh` fill.
 */
@Composable
fun SegmentedCardGroup(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: SegmentedCardGroupScope.() -> Unit,
) {
    val entries = SegmentedCardGroupScopeImpl().apply(content).entries
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap),
    ) {
        entries.forEachIndexed { index, entry ->
            SegmentedCardRow(
                index = index,
                count = entries.size,
                modifier = entry.modifier,
                containerColor = containerColor,
                content = entry.content,
            )
        }
    }
}

private class SegmentedCardEntry(
    val modifier: Modifier,
    val content: @Composable () -> Unit,
)

private class SegmentedCardGroupScopeImpl : SegmentedCardGroupScope {
    val entries = mutableListOf<SegmentedCardEntry>()

    override fun item(modifier: Modifier, content: @Composable () -> Unit) {
        entries += SegmentedCardEntry(modifier = modifier, content = content)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SegmentedCardGroupPreview() {
    DastLauncherTheme {
        SegmentedCardGroup {
            item { SettingsValueRow(title = "Theme", value = "Follow the system", onClick = {}) }
            item {
                SettingsSwitchRow(
                    title = "Pitch black",
                    summary = "Use pure black surfaces in dark theme",
                    checked = false,
                    onCheckedChange = {},
                )
            }
            item { SettingsNavigationRow(title = "Icon shape", summary = "Circle", onClick = {}) }
        }
    }
}
