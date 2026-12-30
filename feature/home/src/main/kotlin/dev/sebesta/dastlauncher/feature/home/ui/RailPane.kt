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
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailLetterBubble
import kotlin.math.max

@Composable
internal fun RailPane(scene: HomeScene, backIsIdle: Boolean, presence: () -> Float = { 1f }) {
    ExpressiveMotion {
        CommittedRail(scene, backIsIdle, presence)
        SelectedEntryBubble(scene)
    }
}

@Composable
private fun CommittedRail(scene: HomeScene, backIsIdle: Boolean, presence: () -> Float) {
    val alwaysShown = scene.state.preferences.showAlphabetOnHome
    val outward = -scene.metrics.layout.thumbSide.inwardSign
    HomeRail(
        entries = scene.entries,
        layout = scene.metrics.layout,
        controller = scene.gestures.controller,
        committedEntry = scene.column.shownEntry,
        backdrop = if (scene.scrim.carriesText) Backdrop.Surface else Backdrop.Wallpaper,
        onJump = scene.column::jumpTo,
        modifier = Modifier.graphicsLayer {
            translationX = outward * HomeTokens.RailLeaveShift.toPx() * (1f - presence())
        },
        restVisibility = { presence() * if (alwaysShown) 1f else scene.scrim.visible },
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
        modifier = Modifier.testTag(HomeTestTags.RAIL_BUBBLE),
    )
}
