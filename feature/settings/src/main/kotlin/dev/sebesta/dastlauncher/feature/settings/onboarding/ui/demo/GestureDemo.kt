package dev.sebesta.dastlauncher.feature.settings.onboarding.ui.demo

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.motion.playDemo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.icons.AppIcon
import kotlinx.coroutines.delay

private const val LESSON_MILLIS = 3_600
private const val BETWEEN_MILLIS = 350L
private const val ROWS = 3
private const val HERO = 1
private const val PRESSED_SCALE = 0.96f
private const val FINGER_PRESSED_SCALE = 0.78f
private const val FINGER_ALPHA = 0.4f
private val RowHeight = Sizes.AppRowMinHeight
private val SwipeTravel = 64.dp
private val PopupWidth = 184.dp
private val FingerSize = 40.dp

@Composable
internal fun GestureDemo(
    lesson: GestureLesson,
    apps: List<AppEntry>,
    onFinish: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
) {
    val time = remember { mutableFloatStateOf(0f) }
    val reducedMotion = DastTheme.reducedMotion
    val finished by rememberUpdatedState(onFinish)
    LaunchedEffect(lesson, reducedMotion) {
        if (reducedMotion) {
            time.floatValue = lesson.still
            return@LaunchedEffect
        }
        while (true) {
            playDemo(LESSON_MILLIS) { time.floatValue = it }
            delay(BETWEEN_MILLIS)
            finished()
        }
    }
    val scene = { GestureScene(lesson, time.floatValue) }
    WallpaperSample(modifier.clearAndSetSemantics { contentDescription = description }) {
        Column(Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = Spacing.ExtraLarge)) {
            repeat(ROWS) { index -> SampleRow(index, apps.getOrNull(index), scene) }
        }
        Popup(scene)
        Finger(scene)
        Sheet(apps.getOrNull(HERO), scene)
        OpenedApp(apps.getOrNull(HERO), scene)
    }
}

@Composable
private fun SampleRow(index: Int, app: AppEntry?, scene: () -> GestureScene) {
    val ink = DastTheme.onWallpaperColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(RowHeight)
            .graphicsLayer {
                val now = scene()
                val moved = when (index) {
                    HERO -> -now.lifted
                    HERO - 1 -> now.lifted
                    else -> 0f
                }
                translationY = moved * size.height
                if (index == HERO) {
                    translationX = now.swipe * SwipeTravel.toPx()
                    val scale = 1f - (1f - PRESSED_SCALE) * now.press
                    scaleX = scale
                    scaleY = scale
                }
            },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SampleIcon(app, Sizes.AppIcon)
        if (app == null) {
            PlaceholderLine(Modifier.weight(1f))
        } else {
            Text(
                text = app.label,
                modifier = Modifier.weight(1f),
                style = ink.shadowed(MaterialTheme.typography.titleMedium),
                color = ink.onWallpaper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.Outlined.DragHandle,
            contentDescription = null,
            modifier = Modifier.graphicsLayer { alpha = scene().handles },
            tint = ink.onWallpaper,
        )
    }
}

@Composable
private fun SampleIcon(app: AppEntry?, size: Dp) {
    if (app == null) {
        Box(Modifier.size(size).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape))
    } else {
        AppIcon(id = app.id, label = app.label, size = size)
    }
}

@Composable
private fun PlaceholderLine(modifier: Modifier = Modifier) {
    Spacer(modifier.height(Spacing.Medium).background(MaterialTheme.colorScheme.outlineVariant, CircleShape))
}

@Composable
private fun BoxScope.Finger(scene: () -> GestureScene) {
    val color = DastTheme.onWallpaperColors.onWallpaper
    Spacer(
        Modifier
            .align(Alignment.Center)
            .size(FingerSize)
            .graphicsLayer {
                val now = scene()
                val scale = 1f - (1f - FINGER_PRESSED_SCALE) * now.press
                scaleX = scale
                scaleY = scale
                alpha = now.fingerAlpha * FINGER_ALPHA
                translationX = now.swipe * SwipeTravel.toPx() + now.handles * HandleReach.toPx()
                translationY = -now.lifted * RowHeight.toPx()
            }
            .background(color, CircleShape),
    )
}

private val HandleReach = 116.dp

@Composable
private fun BoxScope.Popup(scene: () -> GestureScene) {
    Column(
        modifier = Modifier
            .align(Alignment.Center)
            .width(PopupWidth)
            .graphicsLayer {
                val shown = scene().popup
                alpha = shown
                val scale = POPUP_FROM + (1f - POPUP_FROM) * shown
                scaleX = scale
                scaleY = scale
                translationY = RowHeight.toPx()
                transformOrigin = TransformOrigin(HALF, 0f)
            }
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        repeat(POPUP_LINES) { ActionLine() }
    }
}

@Composable
private fun ActionLine() {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium), verticalAlignment = Alignment.CenterVertically) {
        Spacer(Modifier.size(Sizes.SmallIcon).background(MaterialTheme.colorScheme.primary, CircleShape))
        PlaceholderLine(Modifier.weight(1f))
    }
}

@Composable
private fun BoxScope.Sheet(app: AppEntry?, scene: () -> GestureScene) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .graphicsLayer { translationY = (1f - scene().sheet) * size.height }
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(Spacing.ExtraLarge),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SampleIcon(app, Sizes.AppIconLarge)
            Text(
                text = app?.label.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        repeat(SHEET_LINES) { ActionLine() }
    }
}

@Composable
private fun BoxScope.OpenedApp(app: AppEntry?, scene: () -> GestureScene) {
    Box(
        modifier = Modifier
            .matchParentSize()
            .graphicsLayer {
                val open = scene().window
                alpha = (open * WINDOW_FADE).coerceAtMost(1f)
                val scale = WINDOW_FROM + (1f - WINDOW_FROM) * open
                scaleX = scale
                scaleY = scale
            }
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        SampleIcon(app, Sizes.BrandLogo)
    }
}

private const val POPUP_FROM = 0.8f
private const val HALF = 0.5f
private const val POPUP_LINES = 2
private const val SHEET_LINES = 2
private const val WINDOW_FROM = 0.3f
private const val WINDOW_FADE = 3f

@Preview
@Composable
private fun GestureDemoPreview() {
    DastLauncherTheme {
        GestureDemo(GestureLesson.Swipe, emptyList(), {}, "", Modifier.fillMaxSize())
    }
}
