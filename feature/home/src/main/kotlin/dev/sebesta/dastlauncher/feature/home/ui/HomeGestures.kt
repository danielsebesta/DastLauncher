package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength

/**
 * Everything the touch arbiter drives: it classifies where a touch began and turns the arbiter's effects into rail
 * movement, row swipes, haptics and events. The fields are refreshed on every composition.
 */
internal class HomeGestures(
    val controller: RailController,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    private val haptics: RailHaptics,
) {
    var highlightedId by mutableStateOf<String?>(null)
        private set

    var thumbSide = ThumbSide.Right
    var reducedMotion = false
    var spatialSpec: AnimationSpec<Float> = spring()
    var appsById: Map<String, AppEntry> = emptyMap()
    var activeLayer = RowLayer.Favourites
    var optionsOpen = false
    var onEvent: (HomeEvent) -> Unit = {}

    /** The window rows between the status bar and the system gesture area, in pixels. Swipes elsewhere do not count. */
    var usableTop = 0f
    var usableBottom = Float.MAX_VALUE
    private var touchStartedInSystemRegion = false

    init {
        controller.listener = RailListener()
    }

    fun classify(position: Offset): TouchTarget {
        touchStartedInSystemRegion = position.y < usableTop || position.y > usableBottom
        val inRail = !optionsOpen && controller.layout.strip.contains(position.x, position.y)
        return when {
            inRail -> TouchTarget.Rail
            else -> bounds.rowAt(activeLayer, position.x, position.y)?.let(TouchTarget::Row) ?: TouchTarget.Other
        }
    }

    fun handle(effect: ArbiterEffect) {
        if (!handleRail(effect) && !handleEmptySpace(effect)) handleRow(effect)
    }

    // A swipe that starts under the status bar or in the system gesture area belongs to the system (gestures rule 7).
    private fun handleEmptySpace(effect: ArbiterEffect): Boolean {
        when (effect) {
            ArbiterEffect.EmptySpaceSwipeUpArmed -> if (!touchStartedInSystemRegion) haptics.tick(TickStrength.Boundary)

            ArbiterEffect.EmptySpaceSwipeUpCommitted ->
                if (!touchStartedInSystemRegion) onEvent(HomeEvent.OpenSearchRequested)

            else -> return false
        }
        return true
    }

    private fun handleRail(effect: ArbiterEffect): Boolean {
        when (effect) {
            is ArbiterEffect.RailDown -> controller.onDown(effect.x, effect.y)

            is ArbiterEffect.RailMove -> {
                controller.onMove(effect.x, effect.y)
                if (controller.choosing.value) updateHighlight(effect.y)
            }

            ArbiterEffect.RailUp -> controller.onUp()

            ArbiterEffect.RailCancel -> controller.onCancel()

            else -> return false
        }
        return true
    }

    private fun handleRow(effect: ArbiterEffect) {
        when (effect) {
            is ArbiterEffect.SwipeMoved ->
                if (!reducedMotion) swipe.pull(effect.key, effect.pull * thumbSide.edgeSign)

            is ArbiterEffect.SwipeArmed -> haptics.tick(TickStrength.Boundary)

            is ArbiterEffect.SwipeDisarmed -> haptics.tick(TickStrength.Letter)

            is ArbiterEffect.SwipeCommitted -> {
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
                requestOptions(effect.key)
            }

            is ArbiterEffect.SwipeCancelled -> swipe.release(animated = !reducedMotion, spec = spatialSpec)

            is ArbiterEffect.LongPressed -> {
                haptics.tick(TickStrength.Boundary)
                requestOptions(effect.key)
            }

            else -> Unit
        }
    }

    private fun updateHighlight(y: Float) {
        val id = bounds.rowAtHeight(RowLayer.AppList, y)
        if (id != highlightedId) {
            highlightedId = id
            haptics.tick(TickStrength.Letter)
        }
    }

    private fun requestOptions(key: String) {
        appsById[key]?.let { onEvent(HomeEvent.AppOptionsRequested(it)) }
    }

    private inner class RailListener : RailController.Listener {
        override fun onSelected(entry: Int) = onEvent(HomeEvent.RailSelected(entry))

        override fun onReleased(entry: Int, launchHighlighted: Boolean) {
            val id = highlightedId
            highlightedId = null
            onEvent(HomeEvent.RailReleased(entry))
            val app = id?.let { appsById[it] }
            if (launchHighlighted && app != null) {
                val source = bounds.boundsOf(RowLayer.AppList, rowId(app.id))?.toSourceBounds()
                onEvent(HomeEvent.AppLaunchRequested(app, source))
            }
        }

        override fun onCancelled() {
            highlightedId = null
            onEvent(HomeEvent.RailCancelled)
        }

        override fun onChoosingChanged(choosing: Boolean) {
            if (!choosing) highlightedId = null
        }
    }
}

@Composable
internal fun rememberHomeGestures(
    state: HomeUiState.Ready,
    metrics: HomeMetrics,
    entries: List<RailEntry>,
    presentation: ListLayerPresentation,
    reducedMotion: Boolean,
    onEvent: (HomeEvent) -> Unit,
): HomeGestures {
    val scope = rememberCoroutineScope()
    val haptics = rememberRailHaptics()
    val config = rememberRailConfig(metrics.layout, entries, state.preferences)
    val gestures = remember {
        val controller = RailController(scope, haptics, metrics.layout, config)
        HomeGestures(controller, RowBoundsRegistry(), RowSwipeState(scope), haptics)
    }
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val appsById = remember(state.favourites, state.sections, state.privateSpace) {
        (state.favourites + state.sections.flatMap { it.entries } + state.privateSpace?.entries.orEmpty())
            .associateBy { rowId(it.id) }
    }
    gestures.controller.layout = metrics.layout
    gestures.controller.config = config
    gestures.controller.reducedMotion = reducedMotion
    gestures.controller.motionSpec = spatialSpec
    gestures.thumbSide = state.preferences.thumbSide
    gestures.reducedMotion = reducedMotion
    gestures.spatialSpec = spatialSpec
    gestures.appsById = appsById
    gestures.activeLayer = if (presentation.section != null) RowLayer.AppList else RowLayer.Favourites
    gestures.optionsOpen = state.optionsFor != null
    gestures.onEvent = onEvent
    gestures.usableTop = metrics.topInset
    gestures.usableBottom = metrics.topInset + metrics.usableHeight
    return gestures
}

@Composable
private fun rememberRailConfig(layout: RailLayout, entries: List<RailEntry>, preferences: HomePreferences): RailConfig {
    val density = LocalDensity.current
    return remember(layout, entries, preferences.tickPerLetter, preferences.launchOnLift, density) {
        with(density) {
            RailConfig(
                geometry = layout.geometry,
                tickStrengths = entries.map { it.tickStrength },
                ticksEnabled = preferences.tickPerLetter,
                chooseEnabled = preferences.launchOnLift,
                chooseEngageDistance = HomeTokens.ChooseEngage.toPx(),
                chooseDisengageDistance = HomeTokens.ChooseDisengage.toPx(),
            )
        }
    }
}
