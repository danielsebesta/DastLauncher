package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailHaptics
import dev.sebesta.dastlauncher.core.ui.swipe.RowSwipeRule
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderMemberSwipe

@Composable
internal fun rememberMemberRowSwipe(member: FolderMember, onEvent: (AppPopupEvent) -> Unit): MemberRowSwipe {
    val scope = rememberCoroutineScope()
    val row = remember { MemberRowSwipe(scope) }
    val spec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    row.memberId = member.id
    row.onEvent = onEvent
    row.haptics = rememberRailHaptics()
    row.reducedMotion = DastTheme.reducedMotion
    row.spec = spec
    return row
}

internal fun Modifier.memberSwipe(
    row: MemberRowSwipe,
    kind: FolderMember.Kind,
    swipe: FolderMemberSwipe?,
): Modifier {
    if (swipe == null) return this
    val opensPopup = kind == FolderMember.Kind.App
    return onPlaced { row.coordinates = it }
        .pointerInput(row, opensPopup, swipe) {
            val distances = MemberSwipeDistances(
                slop = viewConfiguration.touchSlop,
                popup = RowSwipeRule.POPUP_DISTANCE_DP.dp.toPx(),
                arm = RowSwipeRule.ARM_DISTANCE_DP.dp.toPx(),
            )
            detectMemberSwipe(
                claims = { dx -> if (dx * swipe.thumbSide.edgeSign > 0f) swipe.towardThumb else swipe.towardOther },
                start = { direction ->
                    row.direction = direction
                    MemberSwipeGesture(opensPopup, distances, row)
                },
            )
        }
        .graphicsLayer { translationX = row.shift }
}
