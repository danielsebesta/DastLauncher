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
    private val clock: () -> Long = { System.nanoTime() / NANOS_PER_MS },
) {
    /** Shared with the widget host: where the widget is, and who to tell about its long-press. */
    val widgetSlot = WidgetSlotState()

    /** The glance header's widget slot: where a clock-replacing widget reports its bounds and long-press. */
    val clockWidgetSlot = WidgetSlotState()

    /**
     * The rail-chosen row. Rows read this state through their own `derivedStateOf`; the surface must not
     * read [highlighted] in composition, or every scrub step recomposes the whole column.
     */
    val highlightedState = mutableStateOf<RowRef?>(null)

    var highlighted: RowRef? by highlightedState
        private set

    var thumbSide = ThumbSide.Right
    var reducedMotion = false
    var spatialSpec: AnimationSpec<Float> = spring()
    var appsById: Map<String, AppEntry> = emptyMap()

    /** The shortcut rows by their stable key: a swipe or long-press on one opens its Shortcut sheet. */
    var shortcutsByKey: Map<String, HomeShortcut> = emptyMap()

    /** The suggested rows by row key: a sideways swipe on one dismisses the suggestion (parity H5). */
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

    /** The rail teach hint is up (parity O4); the next rail touch ends its showing. Refreshed per composition. */
    var railTeachActive = false

    /** The favourites block's row keys in order, refreshed on every composition; a drag arms against it. */
    var favouriteKeys: List<String> = emptyList()

    /** The touch slop in pixels: a favourite only counts as dragged once the finger passes it after arming. */
    var dragThreshold = 0f

    private var touchedRow: RowRef? = null
    private var touchedWidgetSlot: WidgetSlotState? = null
    private var longPressMenuKey: String? = null
    var onEvent: (HomeEvent) -> Unit = {}

    /** The Dast Button's bounds in the window; a touch there is the button's own. Zero while it is turned off. */
    var actionButtonBounds: Rect = Rect.Zero

    /** The glance header's bounds; a long-press there opens the glance sheet, not the home menu. */
    var headerBounds: () -> Rect = { Rect.Zero }

    /** The media card as last placed; while attached, touches on it are its own, sideways drags included. */
    var mediaCard: LayoutCoordinates? = null

    /** Where the column starts; a touch above it is in the header zone. */
    var topLine = 0f

    /** The window rows between the status bar and the system gesture area, in pixels. Swipes elsewhere do not count. */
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
        // An open widget editor (the resize frame and its grips) owns every touch on it, over the widget and around it.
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

    // A swipe that starts under the status bar or in the system gesture area belongs to the system (gestures rule 7).
    private fun handleEmptySpace(effect: ArbiterEffect): Boolean {
        if (effect !is ArbiterEffect.EmptySpaceTapped) emptySpaceDoubleTap.clear()
        when (effect) {
            ArbiterEffect.EmptySpaceLongPressed -> if (!touchStartedInSystemRegion) {
                haptics.tick(TickStrength.Boundary)
                // Gestures r17–20: empty-space long-press opens the home menu; the picker stays a menu row.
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
            // A rail touch is the hint's dismissal (parity O4); the touch itself still scrubs as usual.
            if (railTeachActive) onEvent(HomeEvent.RailTeachDismissed)
        }
        return railDoubleTap.handle(effect, eventTimeMs ?: clock())
    }

    private fun handleRow(effect: ArbiterEffect) {
        when (effect) {
            // The row follows the finger even with reduced motion: that is direct manipulation, not animation, and
            // without it a swipe gives no sign of where it is heading. Only the settle afterwards stays instant.
            is ArbiterEffect.SwipeMoved -> {
                val edgeSign = if (effect.towardThumb) thumbSide.edgeSign else -thumbSide.edgeSign
                swipe.pull(effect.key, effect.pull * edgeSign)
            }

            is ArbiterEffect.SwipeArmed -> haptics.tick(TickStrength.Boundary)

            is ArbiterEffect.SwipeDisarmed -> haptics.tick(TickStrength.Letter)

            is ArbiterEffect.SwipeCommitted -> {
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
                // A suggested row's swipe dismisses it, whichever edge it was pulled toward.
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
                // A favourite can still become a reorder drag; its menu closes when that movement starts.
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
                // Arm against the heights the bounds registry knows; a favourite scrolled out of view has
                // no measured height yet, so it borrows the dragged row's. Without even that there is
                // nothing to drag against, and the sheet opens as it always did.
                val draggedHeight = bounds.boundsOf(RowLayer.Favourites, effect.key)?.height
                if (draggedHeight == null) {
                    requestOptions(effect.key)
                } else {
                    // Heights follow the order on screen, which is the one the drag works in.
                    val heights = drag.order(favouriteKeys).map {
                        bounds.boundsOf(RowLayer.Favourites, it)?.height ?: draggedHeight
                    }
                    if (!drag.arm(effect.key, favouriteKeys, heights, dragThreshold)) {
                        requestOptions(effect.key)
                    }
                }
            }

            is ArbiterEffect.DragMoved -> {
                // A row that could not be armed (a mode shows its own list) keeps its menu.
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

    /**
     * Runs a row-swipe binding (gestures spec rule 22). A folder row has no popup and no app details, so any action
     * opens its Folder sheet. A shortcut row has no Row popup either, so any action opens its Shortcut sheet
     * (app-popup rule 27). The Row popup grows from the row the touch started on.
     */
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

/** The non-gesture move: the rows at two positions of the block as it is on screen. */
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
    gestures.thumbSide = state.preferences.thumbSide
    gestures.reducedMotion = reducedMotion
    gestures.spatialSpec = spatialSpec
    gestures.appsById = appsById
    gestures.shortcutsByKey = shortcutsByKey
    gestures.suggestionsByKey = remember(state.suggestedApps) { state.suggestedApps.associateBy { rowId(it.id) } }
    val favouriteKeys = remember(state.favouriteItems) { state.favouriteItems.map(::favouriteRowKey) }
    // Under a mode the block is the mode's own list and a move would be refused, so there is nothing to drag.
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

    // The clock widget sits inside the header's bounds, so it is checked before the header zone.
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

/** A row-swipe action other than the popup; one meant for home goes through the same mapping as the home gestures. */
private fun rowSwipeEvent(action: GestureAction, app: AppEntry): HomeEvent? =
    if (action == GestureAction.OpenAppInfo) HomeEvent.AppInfoRequested(app) else action.toHomeEvent()

private const val NANOS_PER_MS = 1_000_000L
