package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberExpressiveOverscrollEffect
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.ui.input.onWheelScroll
import dev.sebesta.dastlauncher.core.ui.search.SearchReveal
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.mediacard.MediaCard
import dev.sebesta.dastlauncher.feature.mediacard.MediaCardEvent
import dev.sebesta.dastlauncher.feature.mediacard.MusicAppSuggestionCard
import kotlin.math.max

@Composable
@Suppress("LongMethod")
internal fun HomeSurface(
    scene: HomeScene,
    header: @Composable () -> Unit,
    onHeaderHeight: (Int) -> Unit,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    searchReveal: SearchReveal? = null,
    contentDirection: LayoutDirection = LayoutDirection.Ltr,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    val swipeArm = with(LocalDensity.current) { HomeTokens.SwipeArm.toPx() }
    val column = scene.column
    val listClosed by remember(scene.state, column) {
        derivedStateOf { !column.listOpen && !scene.state.sheetOpen && scene.state.pausedPrompt == null }
    }
    val atRest by remember(listClosed, column) { derivedStateOf { listClosed && column.atRest } }
    val searchFromColumn by remember(column.listState) { derivedStateOf { !column.listState.canScrollForward } }
    val emptySpaceDoubleTapEnabled = scene.state.gestures.doubleTap != GestureAction.Nothing
    val rowSwipeTowardThumb = scene.state.gestures.rowSwipeTowardThumb != GestureAction.Nothing
    val rowSwipeTowardOther = scene.state.gestures.rowSwipeTowardOther != GestureAction.Nothing
    val arbiterConfig = remember(
        viewConfiguration,
        swipeArm,
        thumbSide,
        atRest,
        listClosed,
        searchFromColumn,
        emptySpaceDoubleTapEnabled,
        rowSwipeTowardThumb,
        rowSwipeTowardOther,
    ) {
        ArbiterConfig(
            viewConfiguration.touchSlop,
            swipeArm,
            thumbSide,
            atRest = atRest,
            searchFromColumn = searchFromColumn,
            emptySpaceDoubleTapEnabled = emptySpaceDoubleTapEnabled,
            rowSwipeTowardThumb = rowSwipeTowardThumb,
            rowSwipeTowardOther = rowSwipeTowardOther,
            listClosed = listClosed,
        )
    }
    val environment = rowEnvironment(scene, onEvent)
    HomeSurfaceKeys(scene, onEvent)
    val arrival = rememberHomeArrival(scene.column.reducedMotion)
    val pull = rememberExpressiveOverscrollEffect(HomeTokens.PullLimit)
    gestures.pull.effect = pull
    gestures.pull.scope = rememberCoroutineScope()
    gestures.pull.searchReveal = searchReveal.takeUnless { scene.column.reducedMotion }
    gestures.pull.searchRevealSpan = with(LocalDensity.current) { HomeTokens.SearchRevealSpan.toPx() }

    Box(
        modifier
            .fillMaxSize()
            .homeArrival(arrival)
            .openListOnWheel(enabled = atRest && !scene.state.editingFavourites) {
                column.jumpTo(1.coerceAtMost(scene.entries.lastIndex))
            }
            .homeTouchArbiter(
                config = arbiterConfig,
                longPressMillis = viewConfiguration.longPressTimeoutMillis,
                classify = gestures::classify,
                onEffect = gestures::handle,
                onTouchEnd = {
                    gestures.pull.release()
                    onEvent(HomeEvent.TouchEnded)
                },
                onPointerTime = { gestures.eventTimeMs = it },
                enabled = !scene.state.editingFavourites,
            ),
    ) {
        SurfaceShades(scene)
        Box(Modifier.matchParentSize().pulledBy(pull)) {
            ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
                ColumnPane(scene, environment, onEvent, widget, setupCards, contentDirection, pull)
            }
            InDirection(contentDirection) { HeaderZone(scene, header, onHeaderHeight) }
        }
        ScrimPanes(scene, atRest, onEvent)
        ReorderDonePill(
            visible = scene.state.editingFavourites,
            onDone = { onEvent(HomeEvent.EditFavouritesDismissed) },
        )
    }
}

@Composable
private fun Modifier.openListOnWheel(enabled: Boolean, open: () -> Unit): Modifier = onWheelScroll { delta ->
    val opens = delta > 0f && enabled
    if (opens) open()
    opens
}

@Composable
private fun HomeSurfaceKeys(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val state = scene.state
    HomeKeyHandler(
        enabled = !state.sheetOpen && state.pausedPrompt == null && state.breakerPause == null,
        shownEntry = { scene.column.shownEntry },
        lastEntry = scene.entries.lastIndex,
        onIntent = { intent ->
            when (intent) {
                HomeKeyIntent.OpenMenu -> onEvent(HomeEvent.HomeMenuRequested)
                HomeKeyIntent.OpenSearch -> onEvent(HomeEvent.OpenSearchRequested)
                is HomeKeyIntent.JumpTo -> scene.column.jumpTo(intent.entry)
            }
        },
    )
}

@Composable
private fun rememberProfileRows(state: HomeUiState.Ready, onEvent: (HomeEvent) -> Unit): ProfileRows =
    remember(
        state.workApps,
        state.privateSpace,
        state.privateSection,
        onEvent,
    ) {
        ProfileRows(
            workApps = state.workApps,
            privateSpace = state.privateSpace,
            privateExpanded = state.privateSection.expanded,
            privateOffersSettings = state.privateSection.offersSettings,
            onWorkPausedChange = { onEvent(HomeEvent.WorkAppsPausedChanged(it)) },
            onPrivateLockChange = { onEvent(HomeEvent.PrivateSpaceLockChanged(it)) },
            onPrivateExpandedChange = { onEvent(HomeEvent.PrivateSpaceExpandedChanged(it)) },
            onPrivateInstallApps = { onEvent(HomeEvent.PrivateSpaceInstallApps) },
            onPrivateSettings = { onEvent(HomeEvent.PrivateSpaceSettings) },
        )
    }

@Composable
private fun ColumnPane(
    scene: HomeScene,
    environment: RowEnvironment,
    onEvent: (HomeEvent) -> Unit,
    widget: (@Composable (WidgetSlotState) -> Unit)?,
    setupCards: (@Composable () -> Unit)?,
    contentDirection: LayoutDirection,
    pull: OverscrollEffect?,
) {
    val density = LocalDensity.current
    val state = scene.state
    val column = scene.column
    val metrics = scene.metrics
    val actions = columnActions(scene, onEvent)
    val widgetSlot = scene.gestures.widgetSlot
    val profileRows = rememberProfileRows(state, onEvent)
    val topPadding = metrics.columnTopPadding(column.listOpen, column.scrubbedEntry)
    column.landingLift = metrics.landingLift()
    val spare = with(density) { metrics.columnSpareHeight(column.listOpen, topPadding).toDp() }
    val mask = rememberColumnMask(scene)
    InDirection(contentDirection) {
        HomeColumn(
            content = ColumnContent(
                favourites = state.favouriteItems,
                sections = state.sections,
                onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
                profileRows = profileRows,
                card = leadingCard(state, scene.gestures, onEvent, setupCards),
                showList = column.listOpen,
                widget = widget?.let { slot -> { slot(widgetSlot) } },
                suggestions = state.suggestedApps,
            ),
            mask = mask,
            listState = column.listState,
            environment = environment,
            contentPadding = PaddingValues(
                top = with(density) { topPadding.toDp() },
                bottom = with(density) { metrics.bottomInset.toDp() } + spare,
            ),
            horizontalPadding = railPadding(
                thumbSide = state.preferences.thumbSide,
                stripWidth = state.preferences.railWidthDp.dp,
                thumbSideClear = with(density) { metrics.thumbSideClearance.toDp() },
                direction = contentDirection,
            ),
            userScrollEnabled = !column.masked && !state.editingFavourites,
            overscroll = pull,
            modifier = Modifier
                .graphicsLayer {
                    compositingStrategy = CompositingStrategy.ModulateAlpha
                    alpha = column.closeFade.alpha.value
                    translationY = column.closeFade.shift.value
                }
                .padding(top = with(density) { metrics.columnStart.toDp() })
                .absolutePadding(
                    left = with(density) { metrics.leftInset.toDp() },
                    right = with(density) { metrics.rightInset.toDp() },
                )
                .columnFades(
                    reducedMotion = column.reducedMotion,
                    bottomInset = metrics.bottomInset,
                    fadeBottom = { column.listState.canScrollForward },
                )
                .semantics { customActions = actions },
        )
    }
}

@Composable
private fun columnActions(scene: HomeScene, onEvent: (HomeEvent) -> Unit): List<CustomAccessibilityAction> {
    val openAppList = stringResource(R.string.home_action_open_app_list)
    val search = stringResource(R.string.home_action_search)
    val notifications = stringResource(R.string.home_action_notifications)
    val addWidget = stringResource(R.string.home_action_add_widget)
    val openSettings = stringResource(R.string.home_settings_row)
    val lockScreen = stringResource(R.string.home_action_lock_screen)
    val lockBound = GestureAction.LockScreen in scene.state.gestures.actions()
    return listOfNotNull(
        CustomAccessibilityAction(openAppList) {
            scene.column.jumpTo(entry = 1.coerceAtMost(scene.entries.lastIndex))
            true
        },
        CustomAccessibilityAction(search) {
            onEvent(HomeEvent.OpenSearchRequested)
            true
        },
        CustomAccessibilityAction(notifications) {
            onEvent(HomeEvent.NotificationShadeRequested)
            true
        },
        CustomAccessibilityAction(addWidget) {
            onEvent(HomeEvent.AddWidgetRequested)
            true
        },
        if (lockBound) {
            CustomAccessibilityAction(lockScreen) {
                onEvent(HomeEvent.LockScreenRequested)
                true
            }
        } else {
            null
        },
        CustomAccessibilityAction(openSettings) {
            onEvent(HomeEvent.OpenSettingsRequested)
            true
        },
    )
}

@Composable
private fun Modifier.columnFades(reducedMotion: Boolean, bottomInset: Float, fadeBottom: () -> Boolean): Modifier {
    val density = LocalDensity.current
    val top = if (reducedMotion) 0f else with(density) { HomeTokens.TopFade.toPx() }
    val bottom = if (reducedMotion) 0f else max(with(density) { HomeTokens.BottomFade.toPx() }, bottomInset)
    return columnEdgeFades(topHeight = top, bottomHeight = bottom, fadeBottom = fadeBottom)
}

private fun leadingCard(
    state: HomeUiState.Ready,
    gestures: HomeGestures,
    onEvent: (HomeEvent) -> Unit,
    setupCards: (@Composable () -> Unit)?,
): (@Composable () -> Unit)? {
    val media = state.mediaCard
    val suggestion = state.musicSuggestion
    val hasLeadingState = media != null || suggestion != null || state.showNotHomeCard
    if (!hasLeadingState && setupCards == null) return null
    return {
        Column {
            media?.let { card ->
                MediaCard(
                    state = card.toCardState(),
                    onEvent = { action ->
                        val bounds = if (action == MediaCardEvent.OpenSession) gestures.mediaCardBounds() else null
                        onEvent(HomeEvent.MediaCardAction(action, bounds))
                    },
                    modifier = Modifier.onGloballyPositioned { gestures.mediaCard = it },
                )
            }
            suggestion?.let {
                MusicAppSuggestionCard(
                    suggestion = it,
                    onEvent = { event -> onEvent(HomeEvent.MusicSuggestionEvent(event)) },
                )
            }
            if (state.showNotHomeCard) {
                NotHomeCard(
                    onSetAsHome = { onEvent(HomeEvent.SetAsHomeRequested) },
                    onDismiss = { onEvent(HomeEvent.NotHomeCardDismissed) },
                )
            }
            setupCards?.let { cards ->
                Box(Modifier.verticalPaddingWhenShown(Spacing.Small)) { cards() }
            }
        }
    }
}

@Composable
private fun BoxScope.HeaderZone(scene: HomeScene, header: @Composable () -> Unit, onHeight: (Int) -> Unit) {
    val density = LocalDensity.current
    val preferences = scene.state.preferences
    val metrics = scene.metrics
    val direction = LocalLayoutDirection.current
    val railOnStart = railOnStart(preferences.thumbSide, direction)
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val drag = remember { MutableInteractionSource() }
    val dragging by drag.collectIsDraggedAsState()
    scene.gestures.headerBounds = {
        coordinates.value?.takeIf { it.isAttached && scene.headerAlpha() > 0f }?.boundsInWindow() ?: Rect.Zero
    }
    val headerShown by remember(scene) { derivedStateOf { scene.headerAlpha() > 0f } }
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .windowInsetsPadding(
                homeInsets().only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .padding(
                top = with(density) { (metrics.headerMargin + metrics.blockOffset).toDp() },
                start = contentStart(preferences.thumbSide, preferences.stripWidthDp.dp, direction) - Spacing.Small,
                end = if (railOnStart) 0.dp else preferences.stripWidthDp.dp,
            )
            .placedWhile { headerShown || dragging }
            .dragScrollsColumn(
                scene.column.listState,
                enabled = !scene.column.masked && !scene.state.editingFavourites,
                interactionSource = drag,
            )
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.ModulateAlpha
                translationY = -scene.headerShift()
                this.alpha = scene.headerAlpha()
            },
        contentAlignment = Alignment.TopStart,
    ) {
        Box(
            Modifier
                .onSizeChanged { onHeight(it.height) }
                .onGloballyPositioned { coordinates.value = it },
        ) { header() }
    }
}

@Composable
private fun SurfaceShades(scene: HomeScene) {
    ListScrimLayer(scene.scrim)
}

@Composable
private fun BoxScope.ScrimPanes(scene: HomeScene, atRest: Boolean, onEvent: (HomeEvent) -> Unit) {
    ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
        BottomCornerPanes(scene, onEvent)
        val railEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val railSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        val railTravel = if (scene.state.preferences.thumbSide == ThumbSide.Right) 1 else -1
        AnimatedVisibility(
            visible = !scene.state.sheetOpen && !scene.state.editingFavourites && scene.state.preferences.showRail,
            enter = spatialSlideInHorizontally(railEffects, railSpatial) { fullWidth ->
                railTravel * fullWidth /
                    RAIL_SLIDE_DIVISOR
            },
            exit = spatialSlideOutHorizontally(railEffects, railSpatial) { fullWidth ->
                railTravel * fullWidth /
                    RAIL_SLIDE_DIVISOR
            },
            label = "rail pane",
        ) {
            RailPane(scene, showTeachHint = scene.state.railTeach && atRest, onEvent = onEvent)
        }
    }
}

private const val RAIL_SLIDE_DIVISOR = 12
