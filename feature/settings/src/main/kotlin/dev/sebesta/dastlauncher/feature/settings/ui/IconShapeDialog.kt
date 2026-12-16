package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.rememberMorphingIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R

// How far a horizontal swipe must travel, as a share of the preview's width, to step to the neighbouring shape.
private const val SWIPE_STEP_FRACTION = 0.2f

// The preview gives a little as the outline changes, then springs back: the bounce of the expressive moment.
private const val CHANGE_SCALE = 0.9f

/**
 * The icon shape picker: one large preview of the launcher's own icon whose outline morphs into each shape, stepped
 * by a horizontal swipe or by the arrow buttons on either side of the page dots, which are the non-gesture way
 * through. Nothing changes until Apply, so leafing through the shapes never repaints home behind the dialog.
 */
@Composable
internal fun IconShapeDialog(
    selected: AppIconShape,
    onApply: (AppIconShape) -> Unit,
    onDismiss: () -> Unit,
) {
    var index by rememberSaveable { mutableIntStateOf(selected.ordinal) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_icon_shape_title)) },
        text = { IconShapeCarousel(index = index, onIndexChange = { index = it }) },
        confirmButton = {
            TextButton(onClick = { onApply(AppIconShape.entries[index]) }) {
                Text(text = stringResource(R.string.settings_themes_apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

/** The picker's body: the morphing preview, the shape's name, and the arrows around the page dots. */
@Composable
internal fun IconShapeCarousel(
    index: Int,
    onIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shapes = AppIconShape.entries
    val shape = shapes[index]
    val step = { delta: Int -> onIndexChange((index + delta).coerceIn(0, shapes.lastIndex)) }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        MorphingPreview(shape = shape, onStep = step)
        Text(
            text = stringResource(shape.label()),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { liveRegion = LiveRegionMode.Polite },
        )
        IconShapeStepper(index = index, count = shapes.size, onStep = step)
    }
}

@Composable
private fun MorphingPreview(shape: AppIconShape, onStep: (Int) -> Unit) {
    val ownIcon = rememberOwnIconId()
    val ownLabel = stringResource(R.string.onboarding_welcome_name)
    val outline = rememberMorphingIconShape(shape)
    val scale = rememberShapeChangeBounce(shape)
    val currentOnStep by rememberUpdatedState(onStep)
    // A swipe toward the reading start brings the next shape, as a page turns, so the direction follows the layout.
    val towardStart = if (LocalLayoutDirection.current == LayoutDirection.Rtl) 1f else -1f
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clearAndSetSemantics { }
            .pointerInput(towardStart) {
                var travel = 0f
                detectHorizontalDragGestures(
                    onDragStart = { travel = 0f },
                    onDragEnd = {
                        val reached = travel * towardStart / (size.width * SWIPE_STEP_FRACTION)
                        when {
                            reached >= 1f -> currentOnStep(1)
                            reached <= -1f -> currentOnStep(-1)
                        }
                    },
                ) { _, dragAmount -> travel += dragAmount }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
                .clip(outline),
        ) {
            // The icon is drawn whole and the morphing outline cuts it, so every in-between shape shows the real icon.
            AppIcon(id = ownIcon, label = ownLabel, shape = AppIconShape.Square, size = Sizes.BrandLogo)
        }
    }
}

/** A small give and spring back each time the shape changes, but not when the picker opens or motion is reduced. */
@Composable
private fun rememberShapeChangeBounce(shape: AppIconShape): Animatable<Float, AnimationVector1D> {
    val scale = remember { Animatable(1f) }
    val reducedMotion = DastTheme.reducedMotion
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    var shown by remember { mutableStateOf(shape) }
    LaunchedEffect(shape) {
        if (shape == shown) return@LaunchedEffect
        shown = shape
        if (reducedMotion) return@LaunchedEffect
        scale.snapTo(CHANGE_SCALE)
        scale.animateTo(1f, spatial)
    }
    return scale
}

@Composable
private fun IconShapeStepper(index: Int, count: Int, onStep: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = { onStep(-1) }, enabled = index > 0) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.settings_icon_shape_previous),
            )
        }
        PageDots(current = index, count = count, modifier = Modifier.weight(1f))
        IconButton(onClick = { onStep(1) }, enabled = index < count - 1) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = stringResource(R.string.settings_icon_shape_next),
            )
        }
    }
}

@Composable
private fun PageDots(current: Int, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { dot ->
            val color = if (dot == current) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
            Box(
                modifier = Modifier
                    .size(Sizes.UnreadMarker)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

/** The launcher's own launch activity, whose icon the preview wears; any activity name loads the app icon. */
@Composable
private fun rememberOwnIconId(): AppEntryId {
    val context = LocalContext.current
    return remember(context) {
        val activity = context.packageManager.getLaunchIntentForPackage(context.packageName)?.component?.className
        AppEntryId(packageName = context.packageName, activityName = activity.orEmpty(), profileSerial = 0L)
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun IconShapeDialogPreview() {
    DastLauncherTheme {
        IconShapeDialog(selected = AppIconShape.Cookie7, onApply = {}, onDismiss = {})
    }
}
