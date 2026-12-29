package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberExpressiveOverscrollEffect
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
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
    contentDirection: LayoutDirection = LayoutDirection.Ltr,
) {
    val viewConfiguration = LocalViewConfiguration.current
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    val density = LocalDensity.current
    val column = scene.column
    val listClosed by remember(scene.state, column) {
        derivedStateOf { !column.listOpen && !scene.state.sheetOpen && scene.state.pausedPrompt == null }
    }
    val atRest by remember(listClosed, column) { derivedStateOf { listClosed && column.atRest } }
    val backIsIdle = atRest && !scene.covered && !scene.state.backLeavesOverlay
    gestures.backEdgeWidth = if (backIsIdle) 0 else backEdgeWidth(thumbSide)
    gestures.otherBackEdgeWidth = backEdgeWidth(thumbSide.opposite())
    val searchFromColumn by remember(column.listState) { derivedStateOf { !column.listState.canScrollForward } }
    val rowSwipeTowardThumb = scene.state.gestures.rowSwipeTowardThumb != GestureAction.Nothing
    val rowSwipeTowardOther = scene.state.gestures.rowSwipeTowardOther != GestureAction.Nothing
    val popupTowardThumb = scene.state.gestures.rowSwipeTowardThumb == GestureAction.OpenAppSheet
    val popupTowardOther = scene.state.gestures.rowSwipeTowardOther == GestureAction.OpenAppSheet
    val arbiterConfig = remember(
        viewConfiguration,
        density,
        thumbSide,
        atRest,
        listClosed,
        searchFromColumn,
        rowSwipeTowardThumb,
        rowSwipeTowardOther,
        popupTowardThumb,
        popupTowardOther,
    ) {
        ArbiterConfig(
            viewConfiguration.touchSlop,
            swipeArmDistance = with(density) { HomeTokens.SwipeArm.toPx() },
            thumbSide = thumbSide,
            atRest = atRest,
            searchFromColumn = searchFromColumn,
            rowSwipeTowardThumb = rowSwipeTowardThumb,
            rowSwipeTowardOther = rowSwipeTowardOther,
            popupTowardThumb = popupTowardThumb,
            popupTowardOther = popupTowardOther,
            popupDistance = with(density) { HomeTokens.PopupSwipe.toPx() },
            listClosed = listClosed,
            flingDistance = with(density) { HomeTokens.SwipeFling.toPx() },
            flingVelocity = with(density) { HomeTokens.SwipeFlingVelocity.toPx() },
        )
    }
    val environment = rowEnvironment(scene, onEvent)
    HomeSurfaceKeys(scene, onEvent)
    val pull = rememberExpressiveOverscrollEffect(HomeTokens.PullLimit)
    val motion = gestures.motion
    LaunchedEffect(scene.state.editingFavourites) {
        if (scene.state.editingFavourites) motion?.reset()
    }

    Box(
        modifier
            .fillMaxSize()
            .homeArrival(scene.column, scene.scrim, scene.returnLayer)
            .openListOnWheel(enabled = atRest && !scene.state.editingFavourites) {
                column.jumpTo(1.coerceAtMost(scene.entries.lastIndex))
            }
            .homeTouchArbiter(
                config = arbiterConfig,
                longPressMillis = viewConfiguration.longPressTimeoutMillis,
                classify = gestures::classify,
                onEffect = gestures::handle,
                onTouchEnd = { onEvent(HomeEvent.TouchEnded) },
                onPointerTime = { gestures.eventTimeMs = it },
                enabled = !scene.state.editingFavourites,
                onSwipeRelease = { velocity -> motion?.onVerticalDragEnd(velocity) },
                onSwipeCancel = { motion?.onVerticalDragCancel() },
            ),
    ) {
        HomeBody(scene, environment, onEvent, header, onHeaderHeight, widget, setupCards, contentDirection, pull)
        ScrimPanes(scene, backIsIdle, onEvent)
        ReorderControls(scene.state, contentDirection, onEvent)
    }
}

@Composable
private fun BoxScope.HomeBody(
    scene: HomeScene,
    environment: RowEnvironment,
    onEvent: (HomeEvent) -> Unit,
    header: @Composable () -> Unit,
    onHeaderHeight: (Int) -> Unit,
    widget: (@Composable (WidgetSlotState) -> Unit)?,
    setupCards: (@Composable () -> Unit)?,
    contentDirection: LayoutDirection,
    pull: OverscrollEffect?,
) {
    val density = LocalDensity.current
    val motion = scene.gestures.motion
    val listTransition = scene.column.azTransition
    val dropOffsetPx = with(density) { HomeMotionDefaults.HOME_DROP_OFFSET.toPx() }
    val azShiftPx = with(density) { HomeMotionDefaults.AZ_EXIT_SHIFT.toPx() }
    Box(
        Modifier
            .matchParentSize()
            .pulledBy(pull)
            .graphicsLayer { translationY = motion?.overscrollPx?.floatValue ?: 0f },
    ) {
        if (scene.column.listOpen) {
            ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
                HomeRestPane(
                    scene = scene,
                    environment = environment,
                    onEvent = onEvent,
                    setupCards = setupCards,
                    hasWidget = widget != null,
                    contentDirection = contentDirection,
                    modifier = if (listTransition.active) {
                        Modifier.homeDropLayer(listTransition, dropOffsetPx)
                    } else {
                        Modifier.graphicsLayer {
                            val left = 1f - HomeTokens.HOME_LEAVES_FASTER * scene.column.entrance.value
                            alpha = if (scene.column.coversHome) left.coerceAtLeast(0f) else 0f
                        }
                    },
                )
            }
        }
        ProvideScrimContentColors(onScrim = scene.scrim.carriesText) {
            val layer = when (listTransition.phase) {
                AzClosePhase.Exiting -> Modifier.azExitLayer(listTransition, azShiftPx)
                AzClosePhase.Dropping -> Modifier.homeDropLayer(listTransition, dropOffsetPx)
                AzClosePhase.Idle -> Modifier
            }
            ColumnPane(scene, environment, onEvent, widget, setupCards, contentDirection, pull, layer)
        }
        InDirection(contentDirection) { HeaderZone(scene, header, onHeaderHeight) }
    }
}

@Composable
private fun HomeSurfaceKeys(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val state = scene.state
    HomeKeyHandler(
        enabled = !state.sheetOpen && state.pausedPrompt == null && state.breakerPause == null &&
            !state.editingFavourites,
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
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val state = scene.state
    val column = scene.column
    val metrics = scene.metrics
    val actions = columnActions(scene, onEvent)
    val widgetSlot = scene.gestures.widgetSlot
    val profileRows = rememberProfileRows(state, onEvent)
    val topPadding = metrics.columnTopPadding(column.coversHome)
    column.landingLift = metrics.landingLift()
    val spare = with(density) { metrics.columnSpareHeight(column.listOpen, topPadding).toDp() }
    val mask = rememberColumnMask(scene)
    val horizontalPadding = scene.columnPadding(density, contentDirection)
    InDirection(contentDirection) {
        HomeColumn(
            content = ColumnContent(
                favourites = state.favouriteItems,
                sections = state.sections,
                onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
                profileRows = profileRows,
                card = leadingCard(state, scene.gestures, onEvent, setupCards),
                showList = column.listOpen,
                widget = widget?.let { slot ->
                    { ColumnWidget(horizontalPadding, scene.gestures.widgetPicture) { slot(widgetSlot) } }
                },
                suggestions = state.suggestedApps,
            ),
            mask = mask,
            listState = column.listState,
            environment = environment,
            contentPadding = PaddingValues(
                top = with(density) { topPadding.toDp() },
                bottom = with(density) { metrics.bottomInset.toDp() } + spare,
            ),
            horizontalPadding = horizontalPadding,
            userScrollEnabled = !column.masked && !state.editingFavourites,
            overscroll = pull,
            modifier = modifier
                .graphicsLayer {
                    if (column.coversHome) {
                        translationY = HomeTokens.ListRise.toPx() * (1f - column.entrance.value)
                    }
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
private fun HomeRestPane(
    scene: HomeScene,
    environment: RowEnvironment,
    onEvent: (HomeEvent) -> Unit,
    setupCards: (@Composable () -> Unit)?,
    hasWidget: Boolean,
    contentDirection: LayoutDirection,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val state = scene.state
    val metrics = scene.metrics
    val profileRows = rememberProfileRows(state, onEvent)
    val restState = rememberLazyListState()
    val restEnvironment =
        remember(environment) { environment.copy(bounds = RowBoundsRegistry(), landsInIcons = false) }
    val topPadding = metrics.columnTopPadding(coversHome = false)
    val widgetHeight = remember {
        scene.gestures.widgetPicture.height.takeIf { it > 0f }
            ?: scene.gestures.widgetSlot.bounds?.height
            ?: 0f
    }
    InDirection(contentDirection) {
        HomeColumn(
            content = ColumnContent(
                favourites = state.favouriteItems,
                sections = state.sections,
                onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
                profileRows = profileRows,
                card = leadingCard(state, scene.gestures, onEvent, setupCards, tracked = false),
                showList = false,
                widget = if (hasWidget) {
                    { WidgetStandIn(with(density) { widgetHeight.toDp() }, scene.gestures.widgetPicture) }
                } else {
                    null
                },
                suggestions = state.suggestedApps,
            ),
            mask = ColumnMask.None,
            listState = restState,
            environment = restEnvironment,
            contentPadding = PaddingValues(
                top = with(density) { topPadding.toDp() },
                bottom = with(density) { metrics.bottomInset.toDp() },
            ),
            horizontalPadding = scene.columnPadding(density, contentDirection),
            userScrollEnabled = false,
            overscroll = null,
            testTag = null,
            modifier = modifier
                .testTag(HomeTestTags.HOME_REST_LAYER)
                .clearAndSetSemantics {}
                .padding(top = with(density) { metrics.columnStart.toDp() })
                .absolutePadding(
                    left = with(density) { metrics.leftInset.toDp() },
                    right = with(density) { metrics.rightInset.toDp() },
                )
                .columnFades(
                    reducedMotion = scene.column.reducedMotion,
                    bottomInset = metrics.bottomInset,
                    fadeBottom = { restState.canScrollForward },
                ),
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
    tracked: Boolean = true,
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
                    modifier = if (tracked) {
                        Modifier.onGloballyPositioned { gestures.mediaCard = it }
                    } else {
                        Modifier
                    },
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
    val column = scene.column
    val transition = column.azTransition
    val editing = scene.state.editingFavourites
    val dropOffsetPx = with(density) { HomeMotionDefaults.HOME_DROP_OFFSET.toPx() }
    val overscrollMaxTravelPx = with(density) { HomeMotionDefaults.OverscrollMaxTravel.toPx() }
    val headerExtraMaxPx = with(density) { HomeMotionDefaults.OverscrollHeaderExtra.toPx() }
    scene.gestures.headerBounds = { scene.headerBounds(coordinates.value) }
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
                start = contentStart(preferences.thumbSide, preferences.railWidthDp.dp, direction) - Spacing.Small,
                end = if (railOnStart) 0.dp else preferences.stripWidthDp.dp,
            )
            .placedWhile { headerShown || dragging || transition.active }
            .dragScrollsColumn(
                column.listState,
                enabled = !column.masked && !column.coversHome && !editing,
                interactionSource = drag,
            )
            .silencedWhen(column.coversHome || editing)
            .blockTouches(editing)
            .headerLayer(scene, dropOffsetPx, overscrollMaxTravelPx, headerExtraMaxPx),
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
private fun BoxScope.ScrimPanes(scene: HomeScene, backIsIdle: Boolean, onEvent: (HomeEvent) -> Unit) {
    ProvideScrimContentColors(onScrim = scene.scrim.carriesText) {
        BottomCornerPanes(scene, onEvent)
        val railEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        AnimatedVisibility(
            visible = !scene.state.sheetOpen && !scene.state.editingFavourites && scene.state.preferences.showRail,
            enter = EnterTransition.None,
            exit = ExitTransition.None,
            label = "rail pane",
        ) {
            val presence = transition.animateFloat({ railEffects }, label = "rail presence") { state ->
                if (state == EnterExitState.Visible) 1f else 0f
            }
            RailPane(
                scene = scene,
                backIsIdle = backIsIdle,
                presence = { presence.value },
            )
        }
    }
}
