package dev.sebesta.dastlauncher.feature.glance.clockstyle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.DotMatrixClockOptions
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle

/**
 * Every clock style as a live preview, two to a row. A row's two tiles share one height, so a tall style does not
 * leave its neighbour short, and a last row with one style keeps that tile at a column's width instead of
 * stretching it across both. Tapping a tile selects its style.
 */
@Composable
internal fun ClockStyleGrid(
    selected: GlanceClockStyle,
    clock: String,
    onSelect: (GlanceClockStyle) -> Unit,
    modifier: Modifier = Modifier,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        GlanceClockStyle.entries.chunked(COLUMNS).forEach { rowStyles ->
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
            ) {
                rowStyles.forEach { style ->
                    ClockStyleTile(
                        style = style,
                        clock = clock,
                        selected = style == selected,
                        onSelect = { onSelect(style) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        dotMatrix = dotMatrix,
                    )
                }
                if (rowStyles.size < COLUMNS) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private const val COLUMNS = 2

@Preview(widthDp = 360, heightDp = 760)
@Composable
private fun ClockStyleGridPreview() {
    DastLauncherTheme {
        ClockStyleGrid(selected = GlanceClockStyle.Default, clock = "14:30", onSelect = {})
    }
}
