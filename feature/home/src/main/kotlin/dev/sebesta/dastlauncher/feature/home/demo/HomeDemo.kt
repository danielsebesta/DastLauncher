package dev.sebesta.dastlauncher.feature.home.demo

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.component.WallpaperSample
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.playDemo
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.rail.RailConfig
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.RailInput
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.RailLetterBubble
import dev.sebesta.dastlauncher.core.ui.rail.RailTokens
import dev.sebesta.dastlauncher.core.ui.rail.bubblePath
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailHaptics
import dev.sebesta.dastlauncher.core.ui.rail.waveShape
import dev.sebesta.dastlauncher.feature.home.ui.HomeRail
import dev.sebesta.dastlauncher.feature.home.ui.HomeTokens
import dev.sebesta.dastlauncher.feature.home.ui.InDirection
import kotlinx.coroutines.delay

private const val LOOP_MILLIS = 5_200
private const val REST_MILLIS = 900L
private const val RESUME_MILLIS = 2_600L
private const val STILL_ENTRY = 4
private const val STILL_PROGRESS = 0.28f

@Composable
fun HomeDemo(description: String, modifier: Modifier = Modifier, model: HomeDemoViewModel = hiltViewModel()) {
    val sections by model.sections.collectAsStateWithLifecycle()
    HomeDemoCard(sections, description, modifier)
}

@Composable
internal fun HomeDemoCard(
    sections: List<HomeDemoSection>,
    description: String,
    modifier: Modifier = Modifier,
) {
    val direction = LocalLayoutDirection.current
    WallpaperSample(modifier.clearAndSetSemantics { contentDescription = description }) {
        AsPicture {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val entries = remember(sections) { demoEntries(sections) }
                val touch = remember { HomeDemoTouch() }
                val height = constraints.maxHeight.toFloat()
                val layout = rememberDemoLayout(entries.size, constraints.maxWidth.toFloat(), height)
                val controller = rememberDemoController(entries, layout, touch)
                if (!touch.held) DemoLoop(controller, layout, entries.size, touch.count)
                ExpressiveMotion {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .focusProperties { canFocus = false }
                            .scrubbedBy(controller, layout.strip.width, touch),
                    ) {
                        HomeDemoList(sections, entries, controller, direction)
                        HomeRail(
                            entries = entries,
                            layout = layout,
                            controller = controller,
                            committedEntry = 0,
                            onJump = {},
                        )
                        entries.getOrNull(controller.selectedEntry.intValue)?.let {
                            RailLetterBubble(it, controller, top = 0f, bottom = height)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AsPicture(content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(MAX_PICTURE_FONT_SCALE)),
    ) {
        InDirection(LayoutDirection.Ltr, content)
    }
}

private fun demoEntries(sections: List<HomeDemoSection>): List<RailEntry> =
    listOf(RailEntry(key = "favourites", label = "", kind = RailEntryKind.Favourites)) +
        sections.map { RailEntry(key = it.label, label = it.label, kind = RailEntryKind.Section) }

@Composable
private fun rememberDemoLayout(entryCount: Int, width: Float, height: Float): RailLayout {
    val density = LocalDensity.current
    return remember(entryCount, width, height, density) {
        with(density) {
            RailLayout.compute(
                windowWidth = width,
                top = Spacing.Large.toPx(),
                bottom = height - Spacing.ExtraLarge.toPx(),
                entryCount = entryCount,
                stripWidth = Sizes.MinTouchTarget.toPx(),
                closestPitch = RailTokens.MinPitch.toPx(),
                widestPitch = RailTokens.CompactMaxPitch.toPx(),
                thumbSide = ThumbSide.Right,
            )
        }
    }
}

@Composable
private fun rememberDemoController(
    entries: List<RailEntry>,
    layout: RailLayout,
    touch: HomeDemoTouch,
): RailController {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = rememberRailHaptics()
    val reducedMotion = DastTheme.reducedMotion
    val controller = remember(entries, layout, density) {
        RailController(
            scope = scope,
            haptics = { strength -> if (touch.held) haptics.tick(strength) },
            layout = layout,
            config = RailConfig(layout.geometry, entries.map { it.tickStrength }, true, false, 0f, 0f),
            initialStrength = if (reducedMotion) 1f else 0f,
        ).apply {
            wave = waveShape(density)
            bubble.path = bubblePath(density)
            fallbackBubbleDiameter = with(density) { compactLetterBubbleDiameter(density).toPx() }
        }
    }
    controller.reducedMotion = reducedMotion
    ExpressiveMotion {
        controller.motionSpec = MaterialTheme.motionScheme.fastSpatialSpec()
        controller.settleSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
        controller.followSpec = MaterialTheme.motionScheme.fastEffectsSpec()
    }
    return controller
}

@Composable
private fun DemoLoop(controller: RailController, layout: RailLayout, entries: Int, touchedAt: Int) {
    val reducedMotion = DastTheme.reducedMotion
    LaunchedEffect(controller, reducedMotion, touchedAt) {
        val geometry = layout.geometry
        val at = { progress: Float ->
            HomeDemoFinger.position(
                progress = progress,
                width = layout.windowWidth,
                strip = layout.strip.width,
                entryY = { entry -> geometry.top + (entry + HALF) * geometry.pitch },
                entries = entries,
            )
        }
        if (reducedMotion) {
            controller.selectedEntry.intValue = STILL_ENTRY.coerceAtMost(entries - 1)
            controller.place(
                layout.edgeDistance(at(STILL_PROGRESS).x),
                geometry.centerY(STILL_ENTRY.coerceAtMost(entries - 1)),
            )
            return@LaunchedEffect
        }
        if (touchedAt > 0) delay(RESUME_MILLIS)
        while (true) {
            delay(REST_MILLIS)
            var down = false
            try {
                at(0f).let { controller.onDown(it.x, it.y) }
                down = true
                playDemo(LOOP_MILLIS) { progress -> at(progress).let { controller.onMove(it.x, it.y) } }
            } finally {
                if (down) controller.onEnd(RailInput.Up)
            }
        }
    }
}

private fun Modifier.scrubbedBy(controller: RailController, stripWidth: Float, touch: HomeDemoTouch): Modifier =
    pointerInput(controller) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (down.position.x < size.width - stripWidth) return@awaitEachGesture
            down.consume()
            touch.held = true
            controller.onEnd(RailInput.Cancel)
            controller.onDown(down.position.x, down.position.y)
            do {
                val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                if (change != null && change.positionChange() != Offset.Zero) {
                    change.consume()
                    controller.onMove(change.position.x, change.position.y)
                }
            } while (change?.pressed == true)
            controller.onEnd(RailInput.Up)
            touch.held = false
            touch.count++
        }
    }

private const val HALF = 0.5f
private const val MAX_PICTURE_FONT_SCALE = 1.3f

@Preview
@Composable
private fun HomeDemoPreview() {
    DastLauncherTheme {
        HomeDemoCard(HomeDemoSections.Letters, "", Modifier.width(340.dp).height(300.dp))
    }
}
