package dev.sebesta.dastlauncher.feature.home.ui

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
import androidx.compose.ui.util.lerp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import kotlin.math.max

private const val BUBBLE_HIDDEN_SCALE = 0.5f

@Composable
internal fun RailPane(scene: HomeScene, backIsIdle: Boolean) {
    ExpressiveMotion {
        CommittedRail(scene, backIsIdle)
        SelectedEntryBubble(scene)
    }
}

@Composable
private fun CommittedRail(scene: HomeScene, backIsIdle: Boolean) {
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
        keepsBackAway = backIsIdle && backStartsAt(scene.state.preferences.thumbSide),
    )
}

@Composable
private fun SelectedEntryBubble(scene: HomeScene) {
    val controller = scene.gestures.controller
    val entry = scene.entries.getOrNull(controller.selectedEntry.intValue) ?: return
    val density = LocalDensity.current
    val windowHeight = LocalWindowInfo.current.containerSize.height.toFloat()
    RailLetterBubble(
        entry = entry,
        controller = controller,
        top = WindowInsets.statusBars.getTop(density).toFloat(),
        bottom = windowHeight - WindowInsets.navigationBars.getBottom(density),
    )
}

@Composable
internal fun RailLetterBubble(entry: RailEntry, controller: RailController, top: Float, bottom: Float) {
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
                translationY = controller.bubbleY(top, bottom, scale) - size.height / 2f
                scaleX = scale
                scaleY = scale
            }
            .testTag(HomeTestTags.RAIL_BUBBLE),
    )
}

private const val POP_GROWTH = 0.07f

private const val HOP_GROWTH = 0.18f
