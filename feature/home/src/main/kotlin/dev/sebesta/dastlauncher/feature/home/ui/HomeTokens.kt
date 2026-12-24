package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig

internal object HomeTokens {
    val RowVerticalPadding = 4.dp

    val RowStartMargin = 24.dp

    val FolderIconSize = 13.dp
    val FolderIconGap = 2.dp

    val IconLabelGap = 16.dp

    val RowEndMargin = 16.dp

    val StripGap = 8.dp
    val TagGap = 4.dp

    val ListGap = 24.dp

    val ListCloseShift = 56.dp
    val RailLeaveShift = 16.dp

    val SectionHeaderHeight = 40.dp

    val TopFade = 16.dp

    val BottomFade = 24.dp

    val RailTopGap = 16.dp
    const val RAIL_SPAN_FRACTION = 0.49f
    const val SCRUB_RAIL_TOP_FRACTION = 0.2f
    const val RAIL_SPAN_FRACTION_COMPACT = 0.72f

    const val LANDING_WINDOW_FRACTION = 0.15f

    const val SCRUB_LANDING_WINDOW_FRACTION = 0.285f

    const val SCRUB_DIMMED_ALPHA = 0.32f

    const val ARRIVAL_SCALE_FROM = 0.975f

    val PullLimit = 104.dp

    val ReorderRowGap = 2.dp
    val ReorderScrollZone = 96.dp
    val ReorderScrollStep = 6.dp
    const val REORDER_DRAGGED_SCALE = 1.03f

    val ChooseEngage = 72.dp
    val ChooseDisengage = 48.dp
    val SwipeArm = ArbiterConfig.DEFAULT_ARM_DISTANCE_DP.dp
    val PopupSwipe = ArbiterConfig.DEFAULT_POPUP_DISTANCE_DP.dp
    val SwipeFling = ArbiterConfig.DEFAULT_FLING_DISTANCE_DP.dp
    val SwipeFlingVelocity = ArbiterConfig.DEFAULT_FLING_VELOCITY_DP.dp

    val HeaderTopMargin = 32.dp

    val HeaderGap = 4.dp

    val CompactHeight = 480.dp
    val HeaderTopMarginCompact = 8.dp
    val HeaderGapCompact = 2.dp

    val BlockMinTopGap = 4.dp

    val BlockMoveStep = 24.dp

    val BlockMinRoom = 112.dp

    const val BLOCK_MAX_TOP_SHARE = 0.38f

    val ActionButtonSize = 56.dp
    val ActionButtonBottomMargin = 16.dp
    val ActionButtonSideMargin = 20.dp
    val ActionButtonCorner = 20.dp
    val ActionButtonPressedCorner = 12.dp

    val ActionButtonZone = 88.dp

    val ActionButtonSideZone = 96.dp

    const val ACTION_SWIPE_SHARE = 0.75f
}
