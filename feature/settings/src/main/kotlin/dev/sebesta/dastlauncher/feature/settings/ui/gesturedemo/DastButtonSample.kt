package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.DastMark
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.designsystem.shape.chosenIconShapeOrNull
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.optionFor
import dev.sebesta.dastlauncher.feature.settings.ui.look

@Composable
internal fun DastButtonSample(
    button: DastButtonSettings,
    apps: List<GestureAppOption>,
    onInput: (DastDemoInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(R.string.settings_dast_demo_sample)
    val swipeLabel = stringResource(R.string.settings_dast_button_swipe_title)
    val travelUp = remember { mutableFloatStateOf(0f) }
    val lift = settledTravel { travelUp.floatValue }
    val accents = DastTheme.onWallpaperColors.accents
    Box(
        modifier = modifier
            .size(ButtonSize)
            .focusRing(rememberFocusRingColors(onWallpaper = true))
            .clip(chosenIconShapeOrNull() ?: MaterialTheme.shapes.large)
            .background(accents.container.takeOrElse { MaterialTheme.colorScheme.primaryContainer })
            .combinedClickable(
                role = Role.Button,
                onLongClickLabel = stringResource(R.string.wizard_gesture_hold),
                onLongClick = { onInput(DastDemoInput.Hold) },
                onClick = { onInput(DastDemoInput.Tap) },
            )
            .sampleSwipeUp(
                travelUp = { travelUp.floatValue },
                onTravel = { travelUp.floatValue = it },
                onSwipe = { onInput(DastDemoInput.SwipeUp) },
            )
            .semantics {
                contentDescription = name
                customActions = listOf(
                    CustomAccessibilityAction(swipeLabel) {
                        onInput(DastDemoInput.SwipeUp)
                        true
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        SampleGlyph(
            button = button,
            apps = apps,
            modifier = Modifier.graphicsLayer {
                translationY = -(lift.value / SwipeThreshold.toPx()).coerceIn(0f, 1f) * SwipeLift.toPx()
            },
        )
    }
}

@Composable
private fun Modifier.sampleSwipeUp(
    travelUp: () -> Float,
    onTravel: (Float) -> Unit,
    onSwipe: () -> Unit,
): Modifier {
    val density = LocalDensity.current
    val state = rememberDraggableState { delta -> onTravel((travelUp() - delta).coerceAtLeast(0f)) }
    return draggable(
        state = state,
        orientation = Orientation.Vertical,
        onDragStopped = { velocity ->
            val travelled = travelUp()
            onTravel(0f)
            if (with(density) { isSampleSwipeUp(travelled.toDp().value, -velocity.toDp().value) }) onSwipe()
        },
    )
}

internal fun isSampleSwipeUp(travelUpDp: Float, speedUpDpPerSecond: Float): Boolean =
    travelUpDp >= SwipeThreshold.value ||
        (travelUpDp >= SwipeThreshold.value * FLICK_TRAVEL_SHARE && speedUpDpPerSecond >= FLICK_DP_PER_SECOND)

@Composable
private fun SampleGlyph(button: DastButtonSettings, apps: List<GestureAppOption>, modifier: Modifier = Modifier) {
    val tint = DastTheme.onWallpaperColors.accents.onContainer
        .takeOrElse { MaterialTheme.colorScheme.onPrimaryContainer }
    val app = button.tap.target()?.let(apps::optionFor)
    Box(modifier.clearAndSetSemantics {}) {
        when {
            button.useLogo -> DastMark(tint = tint)

            app != null -> AppIcon(
                id = AppEntryId(app.packageName, app.activityName, app.profileSerial),
                label = app.label,
                size = Sizes.RowIcon,
            )

            else -> Icon(
                imageVector = button.tap.look().icon,
                contentDescription = null,
                modifier = Modifier.size(Sizes.RowIcon),
                tint = tint,
            )
        }
    }
}

private fun DastButtonAction.target(): GestureAction.OpenApp? = when (this) {
    is DastButtonAction.OpenApp -> target
    is DastButtonAction.Shortcut -> app
    else -> null
}

private val ButtonSize = 56.dp
private val SwipeThreshold = 42.dp
private val SwipeLift = Spacing.Small
private const val FLICK_TRAVEL_SHARE = 0.5f
private const val FLICK_DP_PER_SECOND = 600f

@Preview
@Composable
private fun DastButtonSamplePreview() {
    DastLauncherTheme { DastButtonSample(button = DastButtonSettings(), apps = emptyList(), onInput = {}) }
}
