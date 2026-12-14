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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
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
    private val column: HomeColumnState,
    val drag: FavouriteDragState = FavouriteDragState(),
) {
    /** Shared with the widget host: where the widget is, and who to tell about its long-press. */
    val widgetSlot = WidgetSlotState()

    var highlighted by mutableStateOf<RowRef?>(null)
        private set

    var thumbSide = ThumbSide.Right
    var reducedMotion = false
    var spatialSpec: AnimationSpec<Float> = spring()
    var appsById: Map<String, AppEntry> = emptyMap()
    var optionsOpen = false

    /** The favourites block's row keys in order, refreshed on every composition; a drag arms against it. */
    var favouriteKeys: List<String> = emptyList()

    /** The touch slop in pixels: a favourite only counts as dragged once the finger passes it after arming. */
    var dragThreshold = 0f

    private var touchedRow: RowRef? = null
    var onEvent: (HomeEvent) -> Unit = {}

    /** The action button's bounds in the window; a touch there is the button's own. */
    var actionButtonBounds: Rect = Rect.Zero

    /** Where the column starts; a touch above it is in the header zone. */
    var topLine = 0f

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
        val inWidget = widgetSlot.bounds?.contains(position) == true
        touchedRow = if (inRail || inWidget) null else bounds.rowAt(position.x, position.y)
        return when {
            actionButtonBounds.contains(position) -> TouchTarget.ActionButton

            inRail -> TouchTarget.Rail

            inWidget -> TouchTarget.Widget

            else -> touchedRow?.let { row ->
                TouchTarget.Row(row.id, favourite = row.layer == RowLayer.Favourites)
            } ?: if (position.y < topLine) TouchTarget.Other else TouchTarget.Gap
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

            ArbiterEffect.EmptySpaceSwipeDownArmed ->
                if (!touchStartedInSystemRegion) haptics.tick(TickStrength.Boundary)

            ArbiterEffect.EmptySpaceSwipeDownCommitted ->
                if (!touchStartedInSystemRegion) onEvent(HomeEvent.NotificationShadeRequested)

            ArbiterEffect.EmptySpaceLongPressed -> if (!touchStartedInSystemRegion) {
                haptics.tick(TickStrength.Boundary)
                // Gestures r17–20: empty-space long-press opens the home menu; the picker stays a menu row.
                onEvent(HomeEvent.HomeMenuRequested)
            }

            ArbiterEffect.WidgetLongPressed -> {
                haptics.tick(TickStrength.Boundary)
                widgetSlot.onLongPress?.invoke()
            }

            else -> return false
        }
        return true
    }

    private fun handleRail(effect: ArbiterEffect): Boolean {
        when (effect) {
            is ArbiterEffect.RailDown -> {
                column.onRailTouched()
                controller.onDown(effect.x, effect.y)
            }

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
                requestRowPopup(effect.key)
            }

            is ArbiterEffect.SwipeCancelled -> swipe.release(animated = !reducedMotion, spec = spatialSpec)

            is ArbiterEffect.LongPressed -> {
                // On a favourite row this is a hold that never turned into a drag: the arm falls away and
                // the sheet opens on lift, as it always did at the long-press time on a list row.
                drag.clearArmed(effect.key)
                haptics.tick(TickStrength.Boundary)
                requestOptions(effect.key)
            }

            is ArbiterEffect.DragArmed,
            is ArbiterEffect.DragMoved,
            is ArbiterEffect.DragCommitted,
            is ArbiterEffect.DragCancelled,
            -> handleDrag(effect)

            else -> Unit
        }
    }

    private fun handleDrag(effect: ArbiterEffect) {
        when (effect) {
            is ArbiterEffect.DragArmed -> {
                haptics.tick(TickStrength.Boundary)
                // Arm against the heights the bounds registry knows; a favourite scrolled out of view has
                // no measured height yet, so it borrows the dragged row's. Without even that there is
                // nothing to drag against, and the sheet opens as it always did.
                val draggedHeight = bounds.boundsOf(RowLayer.Favourites, effect.key)?.height
                if (draggedHeight == null) {
                    requestOptions(effect.key)
                } else {
                    val heights = favouriteKeys.map {
                        bounds.boundsOf(RowLayer.Favourites, it)?.height ?: draggedHeight
                    }
                    if (!drag.arm(effect.key, favouriteKeys, heights, dragThreshold)) {
                        requestOptions(effect.key)
                    }
                }
            }

            is ArbiterEffect.DragMoved -> if (drag.dragTo(effect.offsetY)) {
                haptics.tick(TickStrength.Letter)
            }

            is ArbiterEffect.DragCommitted -> {
                drag.dragTo(effect.offsetY)
                drag.commit()?.let { (from, to) -> onEvent(HomeEvent.Reorder(from, to)) }
            }

            is ArbiterEffect.DragCancelled -> drag.cancel()

            else -> Unit
        }
    }

    private fun updateHighlight(y: Float) {
        val row = bounds.rowAtHeight(y)
        if (row != highlighted) {
            highlighted = row
            haptics.tick(TickStrength.Letter)
        }
    }

    private fun requestRowPopup(key: String) {
        if (key.isFolderKey()) return requestFolder(key)
        val app = appsById[key] ?: return
        val row = touchedRow?.takeIf { it.id == key } ?: return
        val source = bounds.boundsOf(row.layer, row.id)?.toSourceBounds() ?: return
        onEvent(HomeEvent.RowPopupRequested(app, source))
    }

    private fun requestOptions(key: String) {
        if (key.isFolderKey()) return requestFolder(key)
        appsById[key]?.let { onEvent(HomeEvent.AppOptionsRequested(it)) }
    }

    /** A folder row has no Row popup and no App sheet: a swipe, a long-press or a lift all open its Folder sheet. */
    private fun requestFolder(key: String) {
        folderIdOf(key)?.let { onEvent(HomeFolderEvent.Opened(it)) }
    }

    private inner class RailListener : RailController.Listener {
        override fun onSelected(entry: Int) = column.onSelected(entry)

        override fun onReleased(entry: Int, launchHighlighted: Boolean) {
            val row = highlighted
            highlighted = null
            column.onReleased()
            val app = row?.let { appsById[it.id] }
            if (!launchHighlighted || row == null) return
            if (app != null) {
                onEvent(HomeEvent.AppLaunchRequested(app, bounds.boundsOf(row.layer, row.id)?.toSourceBounds()))
            } else {
                requestFolder(row.id)
            }
        }

        override fun onCancelled() {
            highlighted = null
            column.onCancelled()
        }

        override fun onChoosingChanged(choosing: Boolean) {
            if (!choosing) highlighted = null
        }
    }
}

@Composable
internal fun rememberHomeGestures(
    state: HomeUiState.Ready,
    metrics: HomeMetrics,
    entries: List<RailEntry>,
    column: HomeColumnState,
    reducedMotion: Boolean,
    onEvent: (HomeEvent) -> Unit,
): HomeGestures {
    val scope = rememberCoroutineScope()
    val haptics = rememberRailHaptics()
    val config = rememberRailConfig(metrics.layout, entries, state.preferences)
    val gestures = remember {
        val controller = RailController(scope, haptics, metrics.layout, config)
        HomeGestures(controller, RowBoundsRegistry(), RowSwipeState(scope), haptics, column)
    }
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    // The rail wave takes the expressive scheme; row swipe releases stay standard with the list and sheets.
    var railSpec = spatialSpec
    ExpressiveMotion { railSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>() }
    val appsById = remember(state.favourites, state.sections, state.privateSpace) {
        (state.favourites + state.sections.flatMap { it.entries } + state.privateSpace?.entries.orEmpty())
            .associateBy { rowId(it.id) }
    }
    gestures.controller.layout = metrics.layout
    gestures.controller.config = config
    gestures.controller.reducedMotion = reducedMotion
    gestures.controller.motionSpec = railSpec
    gestures.thumbSide = state.preferences.thumbSide
    gestures.reducedMotion = reducedMotion
    gestures.spatialSpec = spatialSpec
    gestures.appsById = appsById
    gestures.favouriteKeys = state.favouriteItems.map(::favouriteRowKey)
    gestures.dragThreshold = LocalViewConfiguration.current.touchSlop
    gestures.optionsOpen = state.sheetOpen
    gestures.onEvent = onEvent
    gestures.topLine = metrics.topLine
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
