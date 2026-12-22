package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import kotlin.math.max

private const val BUBBLE_HIDDEN_SCALE = 0.5f

@Composable
internal fun RailPane(scene: HomeScene, showTeachHint: Boolean, onEvent: (HomeEvent) -> Unit) {
    ExpressiveMotion {
        CommittedRail(scene)
        SelectedEntryBubble(scene)
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
        val teachTravel = if (scene.state.preferences.thumbSide == ThumbSide.Right) 1 else -1
        AnimatedVisibility(
            visible = showTeachHint,
            enter = spatialSlideInHorizontally(effects, spatial) { fullWidth ->
                teachTravel * fullWidth /
                    TEACH_SLIDE_DIVISOR
            },
            exit = spatialSlideOutHorizontally(effects, spatial) { fullWidth ->
                teachTravel * fullWidth /
                    TEACH_SLIDE_DIVISOR
            },
            label = "rail teach hint",
        ) {
            RailTeachHint(
                layout = scene.metrics.layout,
                onFinish = { onEvent(HomeEvent.RailTeachDismissed) },
            )
        }
    }
}

@Composable
private fun CommittedRail(scene: HomeScene) {
    AlphabetRail(
        entries = scene.entries,
        layout = scene.metrics.layout,
        controller = scene.gestures.controller,
        committedEntry = scene.column.shownEntry,
        onJump = scene.column::jumpTo,
        restVisibility = if (scene.state.preferences.showAlphabetOnHome) {
            { 1f }
        } else {
            { scene.scrim.visible }
        },
    )
}

@Composable
private fun SelectedEntryBubble(scene: HomeScene) {
    val controller = scene.gestures.controller
    val entry = scene.entries.getOrNull(controller.selectedEntry.intValue) ?: return
    RailLetterBubble(entry = entry, controller = controller)
}

@Composable
private fun RailLetterBubble(entry: RailEntry, controller: RailController) {
    val density = LocalDensity.current
    val windowHeight = LocalWindowInfo.current.containerSize.height.toFloat()
    val topBar = WindowInsets.statusBars.getTop(density).toFloat()
    val bottomBar = WindowInsets.navigationBars.getBottom(density).toFloat()
    val glyphColor = MaterialTheme.colorScheme.onPrimary
    LetterBubble(
        letter = entry.label,
        compact = true,
        glyph = railEntryGlyph(entry.kind, glyphColor),
        modifier = Modifier
            .onSizeChanged { controller.bubbleDiameter.floatValue = max(it.width, it.height).toFloat() }
            .graphicsLayer {
                val reveal = controller.strength.value.coerceIn(0f, 1f)
                alpha = reveal
                if (reveal <= 0f) return@graphicsLayer
                val hop = controller.bubble.path.arc(controller.bubble.hop.value)
                val scale =
                    lerp(BUBBLE_HIDDEN_SCALE, 1f, reveal) + POP_GROWTH * controller.bubble.pop.value + HOP_GROWTH * hop
                translationX = controller.bubbleX() - size.width / 2f
                translationY = controller.bubbleY(topBar, windowHeight - bottomBar, scale) - size.height / 2f
                scaleX = scale
                scaleY = scale
            }
            .testTag(HomeTestTags.RAIL_BUBBLE),
    )
}

private const val POP_GROWTH = 0.07f

private const val HOP_GROWTH = 0.18f

private const val TEACH_SLIDE_DIVISOR = 4
