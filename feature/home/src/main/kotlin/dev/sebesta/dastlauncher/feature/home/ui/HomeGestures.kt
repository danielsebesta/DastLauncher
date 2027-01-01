package dev.sebesta.dastlauncher.feature.home.ui

import android.view.ViewConfiguration
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.sebesta.dastlauncher.core.designsystem.component.compactLetterBubbleDiameter
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptics
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.ui.rail.RailConfig
import dev.sebesta.dastlauncher.core.ui.rail.RailController
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailHaptics
import dev.sebesta.dastlauncher.core.ui.rail.RailLayout
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.core.ui.rail.bubblePath
import dev.sebesta.dastlauncher.core.ui.rail.rememberRailHaptics
import dev.sebesta.dastlauncher.core.ui.rail.rememberWaveShape
import dev.sebesta.dastlauncher.data.apps.SourceBounds
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterEffect
import dev.sebesta.dastlauncher.feature.home.arbiter.TouchTarget
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.gesture.toHomeEvent
import dev.sebesta.dastlauncher.feature.home.monotonicMs
import dev.sebesta.dastlauncher.feature.home.popup.HeldRowPopup
import dev.sebesta.dastlauncher.feature.home.rail.RailDoubleTapConfig

@Suppress("TooManyFunctions")
internal class HomeGestures(
    val controller: RailController,
    val bounds: RowBoundsRegistry,
    val swipe: RowSwipeState,
    private val haptics: RailHaptics,
    private val touchHaptics: DastHaptics,
    private val column: HomeColumnState,
    val drag: FavouriteDragState = FavouriteDragState(),
    private val clock: () -> Long = ::monotonicMs,
) {
    val widgetSlot = WidgetSlotState()

    val widgetPicture = WidgetPicture()

    val clockWidgetSlot = WidgetSlotState()

    val hasPlacedWidget: Boolean get() = widgetSlot.bounds != null || clockWidgetSlot.bounds != null

    var motion: HomeMotionState? = null

    val favouriteReorder = FavouriteReorder(
        bounds = bounds,
        haptics = haptics,
        drag = drag,
        listState = column.listState,
        keys = { favouriteKeys },
        onMoved = { moved, anchor -> onEvent(HomeEvent.Reorder(moved, anchor)) },
    )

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
    var swipeDownAction: GestureAction = GestureAction.NotificationShade
    var longPressAction: GestureAction = GestureAction.OpenHomeMenu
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

    var favouriteKeys: List<String> = emptyList()

    private var touchedRow: RowRef? = null
    private val popup = HeldRowPopup(
        requestFor = { key ->
            val row = touchedRow?.takeIf { it.id == key }
            val place = row?.let { bounds.boundsOf(it.layer, it.id) }?.translate(-swipe.offsetOf(key), 0f)
            rowPopupRequest(appsById[key], place)
        },
        onEvent = { onEvent(it) },
    )
    private var touchedWidgetSlot: WidgetSlotState? = null
    var onEvent: (HomeEvent) -> Unit = {}

    var onWallpaperTap: (Offset) -> Unit = {}

    var actionButtonBounds: Rect = Rect.Zero

    var headerBounds: () -> Rect = { Rect.Zero }

    var mediaCard: LayoutCoordinates? = null

    fun mediaCardBounds(): SourceBounds? =
        mediaCard?.takeIf { it.isAttached }?.boundsInWindow()?.toSourceBounds()

    var topLine = 0f

    var usableTop = 0f
    var usableBottom = Float.MAX_VALUE
    var backEdgeWidth = 0
    var otherBackEdgeWidth = 0
    private var touchDownMs: Long? = null
    private var touchStartedInSystemRegion = false
    private var touchCaughtTheList = false

    init {
        controller.listener = RailListener()
    }

    @Suppress("CyclomaticComplexMethod")
    fun classify(position: Offset): TouchTarget {
        touchDownMs = eventTimeMs
        touchStartedInSystemRegion = position.y < usableTop || position.y > usableBottom
        val inClockWidget = clockWidgetSlot.bounds?.contains(position) == true
        val inWidget = widgetSlot.bounds?.contains(position) == true
        val rail = controller.layoutAt(position.x, position.y)
            ?.takeUnless { optionsOpen || (inWidget && it.thumbSide != thumbSide) }
        val inStrip = rail?.thumbSide == thumbSide
        val inWidgetEditor = editorAt(position, widgetSlot, clockWidgetSlot)
        val inMediaCard = mediaCard.containsInWindow(position)
        touchedRow = bounds.rowAt(position.x, position.y)
            .takeUnless { inStrip || inWidget || inClockWidget || inMediaCard || inWidgetEditor }
        val row = touchedRow?.let(::rowTarget)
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
                rail = rail?.let {
                    row?.let(TouchTarget::RowInRailZone) ?: railTargetAt(position.x, it, backEdgeAt(it))
                },
                inClockWidget = inClockWidget,
                inWidget = inWidget,
                inMediaCard = inMediaCard,
                row = row,
                topLine = topLine,
            )
        }
        touchCaughtTheList = target != TouchTarget.Other && column.listState.isScrollInProgress
        if (target != TouchTarget.Other && target != TouchTarget.Gap) emptySpaceDoubleTap.clear()
        return target
    }

    private fun rowTarget(row: RowRef) = TouchTarget.Row(
        row.id,
        favourite = row.layer == RowLayer.Favourites,
        suggestion = row.id in suggestionsByKey,
        hasPopup = row.id in appsById && row.id !in suggestionsByKey,
    )

    private fun backEdgeAt(rail: RailLayout): Int =
        if (rail.thumbSide == thumbSide) backEdgeWidth else otherBackEdgeWidth

    fun handle(effect: ArbiterEffect) {
        if (!handleRail(effect) && !handleEmptySpace(effect)) handleRow(effect)
    }

    private fun handleEmptySpace(effect: ArbiterEffect): Boolean {
        if (effect !is ArbiterEffect.EmptySpaceTapped) emptySpaceDoubleTap.clear()
        when (effect) {
            ArbiterEffect.EmptySpaceLongPressed -> if (!touchStartedInSystemRegion) {
                longPressAction.toHomeEvent()?.let { event ->
                    touchHaptics.perform(DastHaptic.LongPress)
                    onEvent(event)
                }
            }

            is ArbiterEffect.EmptySpaceTapped -> {
                if (!touchStartedInSystemRegion) onWallpaperTap(Offset(effect.x, effect.y))
                emptySpaceDoubleTap
                    .onTap(effect.x, effect.y, eventTimeMs ?: clock(), touchStartedInSystemRegion)
                    ?.let(onEvent)
            }

            ArbiterEffect.WidgetLongPressed -> {
                touchHaptics.perform(DastHaptic.LongPress)
                touchedWidgetSlot?.onLongPress?.invoke()
            }

            else -> return handleEmptySpaceSwipe(effect)
        }
        return true
    }

    private fun handleEmptySpaceSwipe(effect: ArbiterEffect): Boolean {
        when (effect) {
            is ArbiterEffect.EmptySpaceSwipePulled -> if (!touchStartedInSystemRegion && !touchCaughtTheList) {
                val travel = if (effect.downward) effect.distance else -effect.distance
                motion?.onVerticalDrag(travel, effect.downward)
            }

            ArbiterEffect.EmptySpaceSwipeUpCommitted, ArbiterEffect.EmptySpaceSwipeDownCommitted -> {
                val downward = effect == ArbiterEffect.EmptySpaceSwipeDownCommitted
                val ignored = touchStartedInSystemRegion || (!downward && motion?.searchDragEnabled == true)
                val event = (if (downward) swipeDownAction else swipeUpAction).toHomeEvent()
                if (ignored || touchCaughtTheList || event == null) return true
                touchHaptics.perform(DastHaptic.GestureThreshold)
                onEvent(event)
            }

            else -> return false
        }
        return true
    }

    fun openDraggedSearch() {
        touchHaptics.perform(DastHaptic.GestureThreshold)
        onEvent(HomeEvent.OpenSearchRequested)
    }

    private fun handleRail(effect: ArbiterEffect): Boolean {
        if (effect is ArbiterEffect.RailDown) {
            emptySpaceDoubleTap.clear()
            if (!column.listOpen) widgetPicture.take(widgetSlot.bounds)
        }
        val touchedMs = touchDownMs.takeIf { effect is ArbiterEffect.RailDown }
        return railDoubleTap.handle(effect, touchedMs ?: eventTimeMs ?: clock())
    }

    private fun handleRow(effect: ArbiterEffect) {
        when (effect) {
            is ArbiterEffect.SwipeMoved -> if (!popup.held) {
                swipe.pull(effect.key, effect.pull * thumbSide.signOf(effect.towardThumb))
            }

            is ArbiterEffect.SwipeArmed -> if (effect.opensPopup) {
                haptics.tick(TickStrength.Letter)
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
                popup.open(effect.key, held = true)
            } else {
                haptics.tick(TickStrength.Boundary)
            }

            is ArbiterEffect.SwipeDisarmed -> if (effect.opensPopup) popup.fold()

            is ArbiterEffect.SwipeCommitted -> {
                if (effect.opensPopup) return popup.release()
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
                val suggestion = suggestionsByKey[effect.key]
                if (suggestion != null) {
                    onEvent(HomeEvent.SuggestionDismissed(suggestion))
                    return
                }
                val action = if (effect.towardThumb) rowSwipeTowardThumbAction else rowSwipeTowardOtherAction
                runRowSwipe(effect.key, action)
            }

            is ArbiterEffect.SwipeCancelled -> {
                popup.fold()
                swipe.release(animated = !reducedMotion, spec = spatialSpec)
            }

            is ArbiterEffect.LongPressed -> {
                touchHaptics.perform(DastHaptic.LongPress)
                requestOptions(effect.key)
            }

            else -> Unit
        }
    }

    private fun updateHighlight(finger: Offset) {
        val row = bounds.rowBeside(finger)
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
            action == GestureAction.OpenAppSheet -> popup.open(key, held = false)
            else -> rowSwipeEvent(action, app)?.let(onEvent)
        }
    }

    private fun requestOptions(key: String) {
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

private fun ThumbSide.signOf(towardThumb: Boolean): Float = if (towardThumb) edgeSign else -edgeSign

private fun rowPopupRequest(app: AppEntry?, place: Rect?): HomeEvent? =
    if (app == null || place == null) null else HomeEvent.RowPopupRequested(app, place.toSourceBounds())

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
    searchTransition: HomeSearchTransition,
): HomeGestures {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val haptics = rememberRailHaptics()
    val touchHaptics by rememberUpdatedState(rememberDastHaptics())
    val config = rememberRailConfig(metrics.layout, entries, state.preferences)
    val gestures = remember {
        val controller = RailController(scope, haptics, metrics.layout, config)
        HomeGestures(controller, RowBoundsRegistry(), RowSwipeState(scope), haptics, {
            touchHaptics.perform(it)
        }, column)
    }
    val motion = remember(scope, searchTransition) { HomeMotionState(scope, searchTransition) }
    val spatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    var railSpec = spatialSpec
    var railSettleSpec = spatialSpec
    var railFollowSpec = spatialSpec
    ExpressiveMotion {
        railSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        railSettleSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
        railFollowSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    }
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
    gestures.favouriteReorder.autoScroll.configure(scope, metrics, density)
    gestures.controller.layout = metrics.layout
    gestures.widgetPicture.host = LocalView.current
    gestures.controller.config = config
    gestures.controller.otherSideReach = if (state.preferences.showRail) {
        with(density) { HomeTokens.RowStartMargin.toPx() }
    } else {
        0f
    }
    gestures.controller.reducedMotion = reducedMotion
    gestures.controller.motionSpec = railSpec
    gestures.controller.settleSpec = railSettleSpec
    gestures.controller.followSpec = railFollowSpec
    gestures.controller.wave = rememberWaveShape()
    gestures.controller.bubble.path = remember(density) { bubblePath(density) }
    gestures.controller.fallbackBubbleDiameter = with(density) { compactLetterBubbleDiameter(density).toPx() }
    gestures.thumbSide = state.preferences.thumbSide
    gestures.reducedMotion = reducedMotion
    gestures.spatialSpec = spatialSpec
    gestures.appsById = appsById
    gestures.shortcutsByKey = shortcutsByKey
    gestures.suggestionsByKey = remember(state.suggestedApps) { state.suggestedApps.associateBy { rowId(it.id) } }
    val favouriteKeys = remember(state.favouriteItems) { state.favouriteItems.map(::favouriteRowKey) }
    val movable = state.modeSwitcher.activeModeName == null || state.editingFavourites
    gestures.favouriteKeys = if (movable) favouriteKeys else emptyList()
    LaunchedEffect(state.editingFavourites) { if (!state.editingFavourites) gestures.favouriteReorder.reset() }
    SideEffect { gestures.drag.sync(gestures.favouriteKeys) }
    SettleDroppedRow(gestures.drag.landing)
    gestures.optionsOpen = state.sheetOpen
    gestures.swipeUpAction = state.gestures.swipeUp
    gestures.swipeDownAction = state.gestures.swipeDown
    gestures.longPressAction = state.gestures.longPress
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
    gestures.motion = motion
    motion.density = density
    motion.reducedMotion = reducedMotion
    motion.searchDragEnabled = state.gestures.swipeUp == GestureAction.OpenSearch
    motion.onOpenSearchRequested = gestures::openDraggedSearch
    gestures.onWallpaperTap = rememberWallpaperTap()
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

private fun railTargetAt(x: Float, layout: RailLayout, backEdgeWidth: Int): TouchTarget {
    val fromWindowEdge = if (layout.thumbSide == ThumbSide.Right) layout.windowWidth - x else x
    return if (fromWindowEdge < backEdgeWidth) TouchTarget.RailAtBackEdge else TouchTarget.Rail
}

private fun touchTargetAt(
    position: Offset,
    actionButtonBounds: Rect,
    headerBounds: Rect,
    rail: TouchTarget?,
    inClockWidget: Boolean,
    inWidget: Boolean,
    inMediaCard: Boolean,
    row: TouchTarget.Row?,
    topLine: Float,
): TouchTarget = when {
    actionButtonBounds.contains(position) -> TouchTarget.ActionButton
    inClockWidget -> TouchTarget.Widget
    headerBounds.contains(position) -> TouchTarget.Header
    rail != null -> rail
    inWidget -> TouchTarget.Widget
    inMediaCard -> TouchTarget.Card
    row != null -> row
    position.y < topLine -> TouchTarget.Other
    else -> TouchTarget.Gap
}

private fun rowSwipeEvent(action: GestureAction, app: AppEntry): HomeEvent? =
    if (action == GestureAction.OpenAppInfo) HomeEvent.AppInfoRequested(app) else action.toHomeEvent()

@Composable
private fun SettleDroppedRow(landing: RowLanding) {
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(landing.row) { landing.settle(spec) }
}
