package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.shape.chosenIconShapeOrNull
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.TouchOrigin
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.label
import dev.sebesta.dastlauncher.feature.settings.ui.rowSwipeLeft
import dev.sebesta.dastlauncher.feature.settings.ui.rowSwipeRight

internal const val GESTURE_SANDBOX_TAG = "gestureSandbox"

@Composable
internal fun GestureSandboxPane(
    thumbSide: ThumbSide,
    onGesture: (ConfigurableGesture) -> Unit,
    modifier: Modifier = Modifier,
) {
    val name = stringResource(R.string.settings_gesture_demo_pane)
    val alternatives = touchGestures(thumbSide).map { gesture ->
        CustomAccessibilityAction(stringResource(gesture.label(thumbSide))) {
            onGesture(gesture)
            true
        }
    }
    WallpaperSample(
        modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = name
            customActions = alternatives
            testTag = GESTURE_SANDBOX_TAG
        },
    ) {
        EmptySpace(thumbSide, onGesture, Modifier.matchParentSize())
        SampleRow(thumbSide, onGesture, Modifier.align(Alignment.BottomCenter).padding(top = EmptySpaceHeight))
    }
}

private fun touchGestures(thumbSide: ThumbSide): List<ConfigurableGesture> = listOf(
    ConfigurableGesture.SwipeUp,
    ConfigurableGesture.SwipeDown,
    ConfigurableGesture.DoubleTap,
    ConfigurableGesture.LongPress,
    rowSwipeRight(thumbSide),
    rowSwipeLeft(thumbSide),
)

@Composable
private fun EmptySpace(
    thumbSide: ThumbSide,
    onGesture: (ConfigurableGesture) -> Unit,
    modifier: Modifier = Modifier,
) {
    val travel = remember { mutableFloatStateOf(0f) }
    val settled = settledTravel { travel.floatValue }
    Box(
        modifier = modifier.sandboxTouchInput(
            origin = TouchOrigin.EmptySpace,
            thumbSide = thumbSide,
            onTravel = { travel.floatValue = it },
            onGesture = onGesture,
        ),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(Modifier.height(EmptySpaceHeight), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Outlined.TouchApp,
                contentDescription = null,
                modifier = Modifier.size(Sizes.EmptyStateIcon).graphicsLayer {
                    val limit = TravelLimit.toPx()
                    translationY = settled.value.coerceIn(-limit, limit)
                },
                tint = DastTheme.onWallpaperColors.onWallpaper,
            )
        }
    }
}

@Composable
private fun SampleRow(
    thumbSide: ThumbSide,
    onGesture: (ConfigurableGesture) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ink = DastTheme.onWallpaperColors
    val travel = remember { mutableFloatStateOf(0f) }
    val settled = settledTravel { travel.floatValue }
    Box(
        modifier.sandboxTouchInput(
            origin = TouchOrigin.AppRow,
            thumbSide = thumbSide,
            onTravel = { travel.floatValue = it },
            onGesture = onGesture,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Sizes.AppRowMinHeight)
                .graphicsLayer { translationX = settled.value }
                .padding(horizontal = Spacing.ExtraLarge, vertical = Spacing.Small),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(DastTheme.listDensity.iconSize)
                    .background(MaterialTheme.colorScheme.secondaryContainer, chosenIconShapeOrNull() ?: CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(Sizes.RowIcon),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Text(
                text = stringResource(R.string.settings_gesture_demo_sample_app),
                color = ink.onWallpaper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = ink.shadowed(MaterialTheme.typography.titleMedium),
            )
        }
    }
}

private val EmptySpaceHeight = 136.dp
private val TravelLimit = Spacing.ExtraExtraLarge

@Preview(widthDp = 360)
@Composable
private fun GestureSandboxPanePreview() {
    DastLauncherTheme { GestureSandboxPane(thumbSide = ThumbSide.Right, onGesture = {}) }
}
