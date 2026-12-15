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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

/**
 * The Dast Button in the bottom corner on the thumb side (design brief section 3, parity L7 and X5): a tap runs the
 * tap action, a swipe up from the button runs the swipe-up action, and a long-press opens the quick chooser for the
 * tap. Its icon and accessible name follow the tap action. It springs to tighter corners while pressed, the
 * expressive moment the brief gives it; the motion scheme already honours reduced motion. TalkBack offers the
 * swipe-up action and the chooser as custom actions, so no gesture is needed.
 */
@Composable
internal fun DastButton(
    state: DastButtonState,
    onAction: (DastButtonAction) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val currentOnAction by rememberUpdatedState(onAction)
    val currentOnChoose by rememberUpdatedState(onChoose)
    val currentSwipeUp by rememberUpdatedState(state.swipeUp)
    val name = state.tap.label(state.torchOn, state.tapApp)
    val swipeLabel = stringResource(R.string.home_dast_swipe_up, state.swipeUp.label(state.torchOn, state.swipeApp))
    val chooseLabel = stringResource(R.string.home_action_button_choose)
    val swipes = state.swipeUp != DastButtonAction.Nothing
    ExpressiveMotion {
        val corner by animateDpAsState(
            targetValue = if (pressed) HomeTokens.ActionButtonPressedCorner else HomeTokens.ActionButtonCorner,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "dast button corner",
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
                    onClickLabel = name,
                    onLongClickLabel = chooseLabel,
                    onLongClick = onChoose,
                    onClick = { onAction(state.tap) },
                )
                .then(if (swipes) Modifier.swipeUpToRun { currentOnAction(currentSwipeUp) } else Modifier)
                .semantics {
                    contentDescription = name
                    customActions = listOfNotNull(
                        CustomAccessibilityAction(swipeLabel) {
                            currentOnAction(currentSwipeUp)
                            true
                        }.takeIf { swipes },
                        CustomAccessibilityAction(chooseLabel) {
                            currentOnChoose()
                            true
                        },
                    )
                }
                .testTag(HomeTestTags.ACTION_BUTTON),
            contentAlignment = Alignment.Center,
        ) {
            DastButtonGlyph(state)
        }
    }
}

/** What the button draws: the app's own icon for an app action, else the action's glyph. */
@Composable
private fun DastButtonGlyph(state: DastButtonState) {
    val app = state.tapApp
    if (app != null) {
        AppIcon(id = app.id, label = app.label, size = Sizes.RowIcon)
    } else {
        Icon(
            imageVector = state.tap.icon(state.torchOn),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(Sizes.RowIcon),
        )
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

@Preview
@Composable
private fun DastButtonPreview() {
    DastLauncherTheme {
        DastButton(state = DastButtonState(), onAction = {}, onChoose = {})
    }
}

@Preview
@Composable
private fun DastButtonFlashlightOnPreview() {
    DastLauncherTheme {
        DastButton(
            state = DastButtonState(tap = DastButtonAction.Flashlight, torchOn = true),
            onAction = {},
            onChoose = {},
        )
    }
}
