package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.clock.ClockFace
import dev.sebesta.dastlauncher.feature.glance.clock.ClockSize
import dev.sebesta.dastlauncher.feature.glance.clock.wallpaperInk

/**
 * The header's clock in one of the typographic styles. TalkBack hears the full clock, marker included, whatever the
 * style draws.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun StyledClock(
    clock: String,
    style: GlanceClockStyle,
    action: GlanceTapAction,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    dotMatrix: DotMatrixClockOptions = DotMatrixClockOptions(),
    dateDots: String = "",
    date: String = "",
    dotMatrixSecondOverride: Int? = null,
) {
    val actionLabel = tapActionLabel(action)
    val menuLabel = stringResource(R.string.glance_action_open_menu)
    Column(
        modifier = Modifier
            .combinedClickable(
                onClickLabel = actionLabel,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics(mergeDescendants = true) {
                // The dot matrix can carry the date in dots; TalkBack hears it with the time, in words.
                val dotDate = style == GlanceClockStyle.DotMatrix && dotMatrix.showDate && date.isNotEmpty()
                contentDescription = if (dotDate) {
                    "$clock, $date"
                } else {
                    clock
                }
                customActions = menuActions(menuLabel, onLongClick)
            }
            .padding(horizontal = Spacing.Small, vertical = Spacing.ExtraSmall)
            .defaultMinSize(minHeight = Sizes.MinTouchTarget),
    ) {
        ClockFace(
            style = style,
            clock = clock,
            ink = wallpaperInk(),
            size = ClockSize.Header,
            dotMatrix = dotMatrix,
            dateDots = dateDots,
            dotMatrixSecondOverride = dotMatrixSecondOverride,
        )
    }
}
