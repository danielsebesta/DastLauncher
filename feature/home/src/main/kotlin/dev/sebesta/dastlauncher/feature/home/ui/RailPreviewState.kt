package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.RailRoom
import dev.sebesta.dastlauncher.feature.home.rail.railEntries

private const val PREVIEW_WIDTH_DP = 360
private const val PREVIEW_HEIGHT_DP = 640
private const val PREVIEW_RAIL_TOP_DP = 288

internal class RailPreviewState(
    val entries: List<RailEntry>,
    val layout: RailLayout,
    val controller: RailController,
)

@Composable
internal fun rememberRailPreviewState(
    thumbSide: ThumbSide = ThumbSide.Right,
    fingerAtEntry: Int? = null,
): RailPreviewState {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    return remember(thumbSide, fingerAtEntry, density) {
        val entries = railEntries(PreviewData.homeSections)
        val layout = with(density) {
            RailLayout.compute(
                windowWidth = PREVIEW_WIDTH_DP.dp.toPx(),
                railTop = PREVIEW_RAIL_TOP_DP.dp.toPx(),
                columnBottom = PREVIEW_HEIGHT_DP.dp.toPx() - HomeTokens.ActionButtonZone.toPx(),
                entryCount = entries.size,
                stripWidth = HomePreferences().stripWidthDp.dp.toPx(),
                minPitch = HomeTokens.MinPitch.toPx(),
                maxPitch = HomeTokens.MaxPitch.toPx(),
                thumbSide = thumbSide,
                room = RailRoom(
                    top = PREVIEW_HEIGHT_DP.dp.toPx() * HomeTokens.SCRUB_RAIL_TOP_FRACTION,
                    bottom = PREVIEW_HEIGHT_DP.dp.toPx(),
                    pitch = HomeTokens.ScrubPitch.toPx(),
                ),
            )
        }
        val config = RailConfig(
            geometry = layout.geometry,
            tickStrengths = entries.map { it.tickStrength },
            ticksEnabled = false,
            chooseEnabled = false,
            chooseEngageDistance = 0f,
            chooseDisengageDistance = 0f,
        )
        val touching = fingerAtEntry != null
        val shape = waveShape(density)
        val previewEdgeDistance = layout.strip.width / 2f
        val controller = RailController(
            scope = scope,
            haptics = RailHaptics {},
            layout = layout,
            config = config,
            initialStrength = if (touching) 1f else 0f,
        )
        controller.wave = shape
        controller.bubble.path = bubblePath(density)
        controller.fallbackBubbleDiameter = with(density) { compactLetterBubbleDiameter(density).toPx() }
        if (fingerAtEntry != null) {
            controller.selectedEntry.intValue = fingerAtEntry
            controller.place(previewEdgeDistance, layout.geometry.centerY(fingerAtEntry))
        }
        RailPreviewState(entries, layout, controller)
    }
}
