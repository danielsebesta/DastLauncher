package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes

@Composable
internal fun ResizeHandle(
    grip: ResizeGrip,
    active: Boolean,
    onGrab: () -> Unit,
    onDrag: (travelPx: Float) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val currentOnGrab by rememberUpdatedState(onGrab)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnRelease by rememberUpdatedState(onRelease)
    val dot by animateDpAsState(
        targetValue = if (active) Sizes.RowIcon else Sizes.ProfileBadge,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "resize handle",
    )
    Box(
        modifier = modifier
            .size(width = Sizes.MinTouchTarget * 2, height = Sizes.MinTouchTarget)
            .onPlaced { place[0] = it }
            .clearAndSetSemantics { testTag = grip.tag }
            .pointerInput(grip) {
                fun windowY(local: Offset): Float =
                    place[0]?.takeIf { it.isAttached }?.localToWindow(local)?.y ?: local.y
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val startY = windowY(down.position)
                    currentOnGrab()
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) break
                        change.consume()
                        currentOnDrag(windowY(change.position) - startY)
                    }
                    currentOnRelease()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(dot).background(MaterialTheme.colorScheme.primary, CircleShape))
    }
}

@Preview
@Composable
private fun ResizeHandlePreview() {
    DastLauncherTheme { ResizeHandle(ResizeGrip.Bottom, active = true, onGrab = {}, onDrag = {}, onRelease = {}) }
}
