package dev.sebesta.dastlauncher.feature.home.ui

import android.view.ViewConfiguration
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.gesture.toHomeEvent
import dev.sebesta.dastlauncher.feature.home.rail.RailConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapConfig
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.RailLayout
import dev.sebesta.dastlauncher.feature.home.rail.TickStrength

internal class HomeGestures(
    val controller: RailController,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    private val haptics: RailHaptics,
    private val column: HomeColumnState,
    val drag: FavouriteDragState = FavouriteDragState(),
    private val clock: () -> Long = { System.nanoTime() / NANOS_PER_MS },
) {
    val widgetSlot = WidgetSlotState()

    val clockWidgetSlot = WidgetSlotState()

    val pull = HomePull()

    val highlightedState = mutableStateOf<RowRef?>(null)

    var highlighted: RowRef? by highlightedState
        private set

    var thumbSide = ThumbSide.Right
    var reducedMotion = false
    var spatialSpec: AnimationSpec<Float> = spring()
    var appsById: Map<String, AppEntry> = emptyMap()

    var shortcutsByKey: Map<String, HomeShortcut> = emptyMap()

    var suggestionsByKey: Map<String, AppEntry> = emptyMap()
    var optionsOpen = false
    var swipeUpAction: GestureAction = GestureAction.OpenSearch
    var rowSwipeTowardThumbAction: GestureAction = GestureAction.OpenAppSheet
    var rowSwipeTowardOtherAction: GestureAction = GestureAction.OpenAppSheet
    var eventTimeMs: Long? = null

    private val emptySpaceDoubleTap = EmptySpaceDoubleTapTracker()
    private val railDoubleTap = RailDoubleTapHost(
        controller = controller,
        column = column,
        onHighlight = ::updateHighlight,
        onEvent = { onEvent },
    )

    var doubleTapAction: GestureAction
        get() = emptySpaceDoubleTap.action
        set(value) {
            emptySpaceDoubleTap.action = value
        }

    var doubleTapSlop: Float
        get() = emptySpaceDoubleTap.slop
        set(value) {
            emptySpaceDoubleTap.slop = value
        }

    var doubleTapTimeoutMs: Long
        get() = emptySpaceDoubleTap.timeoutMs
        set(value) {
            emptySpaceDoubleTap.timeoutMs = value
        }

    var railDoubleTapConfig: RailDoubleTapConfig
        get() = railDoubleTap.config
        set(value) {
            railDoubleTap.config = value
        }

    var railTeachActive = false

    var favouriteKeys: List<String> = emptyList()

    var dragThreshold = 0f

    private var touchedRow: RowRef? = null
    private var touchedWidgetSlot: WidgetSlotState? = null
    private var longPressMenuKey: String? = null
    var onEvent: (HomeEvent) -> Unit = {}

    var actionButtonBounds: Rect = Rect.Zero

    var headerBounds: () -> Rect = { Rect.Zero }

    var mediaCard: LayoutCoordinates? = null

    var topLine = 0f

    var usableTop = 0f
    var usableBottom = Float.MAX_VALUE
    private var touchStartedInSystemRegion = false

    init {
        controller.listener = RailListener()
    }

    @Suppress("CyclomaticComplexMethod")
    fun classify(position: Offset): TouchTarget {
        touchStartedInSystemRegion = position.y < usableTop || position.y > usableBottom
        val inRail = !optionsOpen && controller.layout.strip.contains(position.x, position.y)
        val inClockWidget = clockWidgetSlot.bounds?.contains(position) == true
        val inWidget = widgetSlot.bounds?.contains(position) == true
        val inWidgetEditor = editorAt(position, widgetSlot, clockWidgetSlot)
        val inMediaCard = mediaCard.containsInWindow(position)
        touchedRow = bounds.rowAt(position.x, position.y)
            .takeUnless { inRail || inWidget || inClockWidget || inMediaCard || inWidgetEditor }
        touchedWidgetSlot = when {
            inWidgetEditor -> null
            inClockWidget -> clockWidgetSlot
            inWidget -> widgetSlot
            else -> null
        }
        val target = if (inWidgetEditor) {
            TouchTarget.Editor
        } else {
            touchTargetAt(
                position = position,
                actionButtonBounds = actionButtonBounds,
                headerBounds = headerBounds(),
                inRail = inRail,
                inClockWidget = inClockWidget,
                inWidget = inWidget,
                inMediaCard = inMediaCard,
                touchedRow = touchedRow,
                topLine = topLine,
                suggestions = suggestionsByKey.keys,
            )
        }
        if (target != TouchTarget.Other && target != TouchTarget.Gap) emptySpaceDoubleTap.clear()
        return target
    }

    fun handle(effect: ArbiterEffect) {
        if (!handleRail(effect) && !handleEmptySpace(effect)) handleRow(effect)
    }

    private fun handleEmptySpace(effect: ArbiterEffect): Boolean {
        if (effect !is ArbiterEffect.EmptySpaceTapped) emptySpaceDoubleTap.clear()
        when (effect) {
            ArbiterEffect.EmptySpaceLongPressed -> if (!touchStartedInSystemRegion) {
                haptics.tick(TickStrength.Boundary)
                onEvent(HomeEvent.HomeMenuRequested)
            }

            is ArbiterEffect.EmptySpaceTapped ->
                emptySpaceDoubleTap
                    .onTap(effect.x, effect.y, eventTimeMs ?: clock(), touchStartedInSystemRegion)
                    ?.let(onEvent)

            ArbiterEffect.WidgetLongPressed -> {
                haptics.tick(TickStrength.Boundary)
                touchedWidgetSlot?.onLongPress?.invoke()
            }

            else -> return handleEmptySpaceSwipe(effect)
        }
        return true
    }

    private fun handleEmptySpaceSwipe(effect: ArbiterEffect): Boolean {
        when (effect) {
            is ArbiterEffect.EmptySpaceSwipePulled -> if (!touchStartedInSystemRegion) {
                pull.follow(effect.distance, revealSearch = swipeUpAction == GestureAction.OpenSearch)
            }

            ArbiterEffect.EmptySpaceSwipeUpArmed -> if (!touchStartedInSystemRegion &&
                swipeUpAction != GestureAction.Nothing
            ) {
                haptics.tick(TickStrength.Boundary)
            }

            ArbiterEffect.EmptySpaceSwipeUpCommitted ->
                if (!touchStartedInSystemRegion) swipeUpAction.toHomeEvent()?.let(onEvent)

            ArbiterEffect.EmptySpaceSwipeDownArmed ->
                if (!touchStartedInSystemRegion) haptics.tick(TickStrength.Boundary)

            ArbiterEffect.EmptySpaceSwipeDownCommitted ->
                if (!touchStartedInSystemRegion) onEvent(HomeEvent.NotificationShadeRequested)

            else -> return false
        }
        return true
    }

    private fun handleRail(effect: ArbiterEffect): Boolean {
        if (effect is ArbiterEffect.RailDown) {
            emptySpaceDoubleTap.clear()
            if (railTeachActive) onEvent(HomeEvent.RailTeachDismissed)
        }
        return railDoubleTap.handle(effect, eventTimeMs ?: clock())
    }

    private fun handleRow(effect: ArbiterEffect) {
        when (effect) {
            is ArbiterEffect.SwipeMoved -> {
                val edgeSign = if (effect.towardThumb) thumbSide.edgeSign else -thumbSide.edgeSign
                swipe.pull(effect.key, effect.pull * edgeSign)
            }

            is ArbiterEffect.SwipeArmed -> haptics.tick(TickStrength.Boundary)

            is ArbiterEffect.SwipeDisarmed -> haptics.tick(TickStrength.Letter)

            is ArbiterEffect.SwipeCommitted -> {
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
                val suggestion = suggestionsByKey[effect.key]
                if (suggestion != null) {
                    onEvent(HomeEvent.SuggestionDismissed(suggestion))
                    return
                }
                val action = if (effect.towardThumb) rowSwipeTowardThumbAction else rowSwipeTowardOtherAction
                runRowSwipe(effect.key, action)
            }

            is ArbiterEffect.SwipeCancelled -> swipe.release(animated = !reducedMotion, spec = spatialSpec)

            is ArbiterEffect.LongPressed -> {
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

    @Suppress("CyclomaticComplexMethod")
    private fun handleDrag(effect: ArbiterEffect) {
        when (effect) {
            is ArbiterEffect.DragArmed -> {
                val draggedHeight = bounds.boundsOf(RowLayer.Favourites, effect.key)?.height
                if (draggedHeight == null) {
                    requestOptions(effect.key)
                } else {
                    val heights = drag.order(favouriteKeys).map {
                        bounds.boundsOf(RowLayer.Favourites, it)?.height ?: draggedHeight
                    }
                    if (!drag.arm(effect.key, favouriteKeys, heights, dragThreshold)) {
                        requestOptions(effect.key)
                    }
                }
            }

            is ArbiterEffect.DragMoved -> {
                if (longPressMenuKey == effect.key && drag.draggedKey == effect.key) {
                    longPressMenuKey = null
                    when {
                        effect.key.isFolderKey() -> onEvent(HomeFolderEvent.Sheet(AppPopupEvent.Close))
                        effect.key in shortcutsByKey -> onEvent(HomeEvent.ShortcutOptionsDismissed)
                        else -> onEvent(HomeEvent.AppOptionsDismissed)
                    }
                }
                if (drag.dragTo(effect.offsetY)) haptics.tick(TickStrength.Letter)
            }

            is ArbiterEffect.DragCommitted -> {
                drag.dragTo(effect.offsetY)
                drag.commit()?.let { (moved, anchor) -> onEvent(HomeEvent.Reorder(moved, anchor)) }
                longPressMenuKey = null
            }

            is ArbiterEffect.DragCancelled -> {
                drag.cancel()
                longPressMenuKey = null
            }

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

    private fun runRowSwipe(key: String, action: GestureAction) {
        val app = appsById[key]
        val shortcut = shortcutsByKey[key]
        when {
            action == GestureAction.Nothing -> Unit

            key.isFolderKey() -> requestFolder(key)

            shortcut != null -> onEvent(HomeEvent.ShortcutOptionsRequested(shortcut))

            app == null -> Unit

            action == GestureAction.OpenAppSheet ->
                touchedRow
                    ?.takeIf { it.id == key }
                    ?.let { bounds.boundsOf(it.layer, it.id) }
                    ?.let { onEvent(HomeEvent.RowPopupRequested(app, it.toSourceBounds())) }

            else -> rowSwipeEvent(action, app)?.let(onEvent)
        }
    }

    private fun requestOptions(key: String) {
        longPressMenuKey = key
        if (key.isFolderKey()) return requestFolder(key)
        shortcutsByKey[key]?.let { return onEvent(HomeEvent.ShortcutOptionsRequested(it)) }
        appsById[key]?.let { onEvent(HomeEvent.AppOptionsRequested(it)) }
    }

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
            val shortcut = row?.let { shortcutsByKey[it.id] }
            if (!launchHighlighted || row == null) return
            when {
                app != null ->
                    onEvent(HomeEvent.AppLaunchRequested(app, bounds.boundsOf(row.layer, row.id)?.toSourceBounds()))

                shortcut != null -> onEvent(
                    HomeEvent.ShortcutRowLaunchRequested(
                        shortcut,
                        bounds.boundsOf(row.layer, row.id)?.toSourceBounds(),
                    ),
                )

                else -> requestFolder(row.id)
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

internal fun HomeGestures.reorder(fromIndex: Int, toIndex: Int) {
    val shown = drag.order(favouriteKeys)
    onEvent(HomeEvent.Reorder(shown.getOrNull(fromIndex) ?: return, shown.getOrNull(toIndex) ?: return))
}

@Composable
@Suppress("LongMethod")
internal fun rememberHomeGestures(
    state: HomeUiState.Ready,
    metrics: HomeMetrics,
    entries: List<RailEntry>,
    column: HomeColumnState,
    reducedMotion: Boolean,
    onEvent: (HomeEvent) -> Unit,
): HomeGestures {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptics = rememberRailHaptics()
    val config = rememberRailConfig(metrics.layout, entries, state.preferences)
    val gestures = remember {
        val controller = RailController(scope, haptics, metrics.layout, config)
        HomeGestures(controller, RowBoundsRegistry(), RowSwipeState(scope), haptics, column)
    }
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    var railSpec = spatialSpec
    ExpressiveMotion { railSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>() }
    val appsById = remember(state.favourites, state.sections, state.privateSpace) {
        val listed = state.sections.flatMap { section ->
            section.rows.filterIsInstance<HomeListRow.App>().map { it.entry }
        }
        (state.favourites + listed + state.privateSpace?.entries.orEmpty())
            .associateBy { rowId(it.id) }
    }
    val shortcutsByKey = remember(state.favouriteItems, state.sections) {
        val favourites = state.favouriteItems.filterIsInstance<HomeFavourite.Shortcut>().map { it.shortcut }
        val listed = state.sections.flatMap { section ->
            section.rows.filterIsInstance<HomeListRow.Shortcut>().map { it.shortcut }
        }
        (favourites + listed).associateBy { it.stableKey }
    }
    val viewConfiguration = LocalViewConfiguration.current
    val context = LocalContext.current
    val doubleTapSlop = remember(context) { ViewConfiguration.get(context).scaledDoubleTapSlop.toFloat() }
    gestures.controller.layout = metrics.layout
    gestures.controller.config = config
    gestures.controller.reducedMotion = reducedMotion
    gestures.controller.motionSpec = railSpec
    gestures.controller.wave = rememberWaveShape()
    gestures.controller.fallbackBubbleDiameter = with(density) { Sizes.LetterBubbleCompact.toPx() }
    gestures.thumbSide = state.preferences.thumbSide
    gestures.reducedMotion = reducedMotion
    gestures.spatialSpec = spatialSpec
    gestures.appsById = appsById
    gestures.shortcutsByKey = shortcutsByKey
    gestures.suggestionsByKey = remember(state.suggestedApps) { state.suggestedApps.associateBy { rowId(it.id) } }
    val favouriteKeys = remember(state.favouriteItems) { state.favouriteItems.map(::favouriteRowKey) }
    gestures.favouriteKeys = if (state.modeSwitcher.activeModeName == null) favouriteKeys else emptyList()
    SideEffect { gestures.drag.sync(gestures.favouriteKeys) }
    gestures.dragThreshold = viewConfiguration.touchSlop
    gestures.optionsOpen = state.sheetOpen
    gestures.swipeUpAction = state.gestures.swipeUp
    gestures.rowSwipeTowardThumbAction = state.gestures.rowSwipeTowardThumb
    gestures.rowSwipeTowardOtherAction = state.gestures.rowSwipeTowardOther
    gestures.doubleTapAction = state.gestures.doubleTap
    gestures.doubleTapSlop = doubleTapSlop
    gestures.doubleTapTimeoutMs = viewConfiguration.doubleTapTimeoutMillis
    gestures.railDoubleTapConfig = RailDoubleTapConfig(
        enabled = state.gestures.doubleTap == GestureAction.LockScreen,
        touchSlop = viewConfiguration.touchSlop,
        doubleTapSlop = doubleTapSlop,
        doubleTapTimeoutMs = viewConfiguration.doubleTapTimeoutMillis,
        longPressTimeoutMs = viewConfiguration.longPressTimeoutMillis,
    )
    gestures.onEvent = onEvent
    gestures.railTeachActive = state.railTeach
    if (state.dastButton == null) gestures.actionButtonBounds = Rect.Zero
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

private fun editorAt(position: Offset, vararg slots: WidgetSlotState): Boolean =
    slots.any { it.editorBounds?.contains(position) == true }

private fun LayoutCoordinates?.containsInWindow(position: Offset): Boolean =
    this?.takeIf { it.isAttached }?.boundsInWindow()?.contains(position) == true

private fun touchTargetAt(
    position: Offset,
    actionButtonBounds: Rect,
    headerBounds: Rect,
    inRail: Boolean,
    inClockWidget: Boolean,
    inWidget: Boolean,
    inMediaCard: Boolean,
    touchedRow: RowRef?,
    topLine: Float,
    suggestions: Set<String>,
): TouchTarget = when {
    actionButtonBounds.contains(position) -> TouchTarget.ActionButton

    inClockWidget -> TouchTarget.Widget

    headerBounds.contains(position) -> TouchTarget.Header

    inRail -> TouchTarget.Rail

    inWidget -> TouchTarget.Widget

    inMediaCard -> TouchTarget.Card

    else -> touchedRow?.let { row ->
        TouchTarget.Row(
            row.id,
            favourite = row.layer == RowLayer.Favourites,
            suggestion = row.id in suggestions,
        )
    } ?: if (position.y < topLine) TouchTarget.Other else TouchTarget.Gap
}

private fun rowSwipeEvent(action: GestureAction, app: AppEntry): HomeEvent? =
    if (action == GestureAction.OpenAppInfo) HomeEvent.AppInfoRequested(app) else action.toHomeEvent()

private const val NANOS_PER_MS = 1_000_000L
