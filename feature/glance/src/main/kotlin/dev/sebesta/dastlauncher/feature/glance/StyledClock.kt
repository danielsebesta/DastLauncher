package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.clock.ClockFace
import dev.sebesta.dastlauncher.feature.glance.clock.ClockSize
import dev.sebesta.dastlauncher.feature.glance.clock.wallpaperInk

@Composable
internal fun StyledClock(
    clock: String,
    style: GlanceClockStyle,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    dotMatrixSecondOverride: Int? = null,
) {
    Column(
        modifier = modifier
            .opens(glanceTap(tapActionLabel(action), onClick, onLongClick))
            .semantics(mergeDescendants = true) { contentDescription = clock }
            .padding(
                start = Spacing.Small,
                top = Spacing.ExtraSmall,
                end = Spacing.Small,
                bottom = if (style == GlanceClockStyle.DotMatrix) Spacing.Small else 0.dp,
            )
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
    ) {
        ClockFace(
            style = style,
            clock = clock,
            ink = wallpaperInk(),
            size = ClockSize.Header,
            dotMatrix = dotMatrix,
            dotMatrixSecondOverride = dotMatrixSecondOverride,
        )
    }
}
