package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/**
 * One row container inside a segmented card group, clipped to [segmentedCardShape] for [index] within [count]
 * and filled with [containerColor] (`surfaceContainerHigh` by default).
 *
 * Use [SegmentedCardGroup] when listing a static or conditional group of rows in a column, or use
 * [SegmentedCardRow] directly inside a `LazyColumn` (`itemsIndexed` with
 * `Arrangement.spacedBy(Spacing.SegmentedGap)`) when lazy item virtualization is needed.
 */
@Composable
fun SegmentedCardRow(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = segmentedCardShape(index = index, count = count),
        color = containerColor,
        content = content,
    )
}

@Preview(widthDp = 360)
@Composable
private fun SegmentedCardRowPreview() {
    DastLauncherTheme {
        SegmentedCardRow(index = 0, count = 1) {
            SettingsNavigationRow(title = "Single segmented card", onClick = {})
        }
    }
}
