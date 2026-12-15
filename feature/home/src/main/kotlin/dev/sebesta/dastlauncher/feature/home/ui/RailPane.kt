package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.rail.BubbleLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.WaveReach
import dev.sebesta.dastlauncher.feature.mediacard.MediaCard
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionCard
import kotlin.math.max
import kotlin.math.roundToInt

/** The rail and its bubble: one of the expressive moments, so they take the expressive motion scheme. */
@Composable
internal fun RailPane(scene: HomeScene, showTeachHint: Boolean, onEvent: (HomeEvent) -> Unit) {
    ExpressiveMotion {
        CommittedRail(scene)
        SelectedEntryBubble(scene)
        // The first-run coach mark sits over the glyphs it teaches (parity O4); it takes no touches.
        if (showTeachHint) {
            RailTeachHint(
                layout = scene.metrics.layout,
                onFinish = { onEvent(HomeEvent.RailTeachDismissed) },
            )
        }
    }
}

/**
 * The rail at the entry the column shows. Its own scope, so a letter step while the column scrolls or the rail scrubs
 * recomposes the rail alone, not the whole surface.
 */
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

/** The bubble at the entry under the finger, in its own scope for the same reason as [CommittedRail]. */
@Composable
private fun SelectedEntryBubble(scene: HomeScene) {
    val controller = scene.gestures.controller
    RailLetterBubble(
        entry = scene.entries.getOrNull(controller.selectedEntry.intValue),
        layout = scene.metrics.layout,
        controller = controller,
    )
}

/**
 * The bubble that names the selected entry, kept inward of the wave and above the thumb (spec rule 28). The
 * design system draws it; home only places it, by the measured size of the bubble it actually draws, so the
 * placement clamps hold for the expressive bubble at every font scale.
 */
@Composable
private fun RailLetterBubble(entry: RailEntry?, layout: RailLayout, controller: RailController) {
    val density = LocalDensity.current
    val gap = with(density) { HomeTokens.BubbleGap.toPx() }
    val lift = with(density) { HomeTokens.BubbleLift.toPx() }
    val reach = WaveReach(
        base = with(density) { HomeTokens.WaveBase.toPx() },
        deadZone = with(density) { HomeTokens.WaveDeadZone.toPx() },
        cap = with(density) { HomeTokens.WaveCap.toPx() },
        share = waveShare(DastTheme.reducedEffects),
    )
    var measured by remember { mutableStateOf(IntSize.Zero) }
    val fallbackDiameter = with(density) { Sizes.LetterBubble.toPx() }
    val diameter = if (measured == IntSize.Zero) fallbackDiameter else max(measured.width, measured.height).toFloat()
    val glyphColor = MaterialTheme.colorScheme.onPrimaryContainer

    LetterBubble(
        letter = entry?.label.orEmpty(),
        modifier = Modifier
            .offset {
                val placement = BubbleLayout.place(
                    fingerY = controller.fingerY.floatValue,
                    diameter = diameter,
                    gap = gap,
                    lift = lift,
                    waveReach = reach.at(controller.edgeDistance.floatValue),
                    layout = layout,
                )
                IntOffset(
                    (placement.centerX - diameter / 2f).roundToInt(),
                    (placement.centerY - diameter / 2f).roundToInt(),
                )
            }
            .onSizeChanged { measured = it }
            .graphicsLayer { alpha = controller.strength.value.coerceIn(0f, 1f) },
        glyph = when (entry?.kind) {
            RailEntryKind.Favourites -> {
                { StarGlyph(glyphColor) }
            }

            RailEntryKind.Settings -> {
                { GearGlyph(glyphColor) }
            }

            else -> null
        },
    )
}
