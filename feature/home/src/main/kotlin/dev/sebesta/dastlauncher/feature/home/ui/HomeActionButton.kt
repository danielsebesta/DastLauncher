package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.home.R

/**
 * The action button in the bottom corner on the thumb side (design brief section 3): a tap runs [tap], a swipe up
 * from the button runs [swipeUp], and a long-press asks to choose the two. It springs to tighter corners while
 * pressed, the expressive moment the brief gives it. TalkBack reads the tap action as its name and offers the swipe
 * action and the choice as custom actions, so no gesture is needed.
 */
@Composable
internal fun HomeActionButton(
    tap: ActionButtonAction,
    swipeUp: ActionButtonAction,
    onAction: (ActionButtonAction) -> Unit,
    onChooseActions: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val currentOnAction by rememberUpdatedState(onAction)
    val swipeLabel = actionLabel(swipeUp)
    ExpressiveMotion {
        val corner by animateDpAsState(
            targetValue = if (pressed) HomeTokens.ActionButtonPressedCorner else HomeTokens.ActionButtonCorner,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "action button corner",
        )
        Box(
            modifier = modifier
                .size(HomeTokens.ActionButtonSize)
                .clip(roundedCornerShape(corner))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .combinedClickable(
                    interactionSource = interactions,
                    indication = ripple(),
                    role = Role.Button,
                    onClickLabel = actionLabel(tap),
                    onLongClickLabel = stringResource(R.string.home_action_button_choose),
                    onLongClick = onChooseActions,
                    onClick = { onAction(tap) },
                )
                .swipeUpToRun { currentOnAction(swipeUp) }
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(swipeLabel) {
                            currentOnAction(swipeUp)
                            true
                        },
                    )
                }
                .testTag(HomeTestTags.ACTION_BUTTON),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(actionIcon(tap)),
                contentDescription = actionLabel(tap),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        }
    }
}

/** Runs [onSwipe] when the finger lifts after travelling up most of the button's width from where it came down. */
private fun Modifier.swipeUpToRun(onSwipe: () -> Unit): Modifier = pointerInput(Unit) {
    val threshold = HomeTokens.ActionButtonSize.toPx() * HomeTokens.ACTION_SWIPE_SHARE
    var travel = 0f
    detectVerticalDragGestures(
        onDragStart = { travel = 0f },
        onDragEnd = { if (-travel >= threshold) onSwipe() },
        onVerticalDrag = { change, dragAmount ->
            change.consume()
            travel += dragAmount
        },
    )
}

@Composable
private fun actionLabel(action: ActionButtonAction): String = when (action) {
    ActionButtonAction.Search -> stringResource(R.string.home_action_search)
    ActionButtonAction.Camera -> stringResource(R.string.home_action_camera)
}

private fun actionIcon(action: ActionButtonAction): Int = when (action) {
    ActionButtonAction.Search -> R.drawable.home_ic_search
    ActionButtonAction.Camera -> R.drawable.home_ic_camera
}

@Preview
@Composable
private fun HomeActionButtonPreview() {
    DastLauncherTheme {
        HomeActionButton(
            tap = ActionButtonAction.Search,
            swipeUp = ActionButtonAction.Camera,
            onAction = {},
            onChooseActions = {},
        )
    }
}

@Preview
@Composable
private fun HomeActionButtonCameraPreview() {
    DastLauncherTheme {
        HomeActionButton(
            tap = ActionButtonAction.Camera,
            swipeUp = ActionButtonAction.Search,
            onAction = {},
            onChooseActions = {},
        )
    }
}
