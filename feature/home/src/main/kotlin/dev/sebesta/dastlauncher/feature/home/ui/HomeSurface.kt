package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.platform.LocalLayoutDirection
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
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.ui.input.onWheelScroll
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

/**
 * One surface over the wallpaper: the header zone at the top, the favourites under it, the action button in the thumb
 * corner and the rail over the column. The A–Z list opens behind the scrim (design brief sections 1 and 5).
 */
@Composable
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
    val swipeArm = with(LocalDensity.current) { HomeTokens.SwipeArm.toPx() }
    val column = scene.column
    // At rest means no list behind the scrim and no sheet or popup over the column (a folder row's sheet included).
    // Read through derived state: scroll-offset reads change on every frame, and only a flip may recompose.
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

    Box(
        modifier
            .fillMaxSize()
            .openListOnWheel(enabled = atRest) { column.jumpTo(1.coerceAtMost(scene.entries.lastIndex)) }
            .homeTouchArbiter(
                config = arbiterConfig,
                longPressMillis = viewConfiguration.longPressTimeoutMillis,
                classify = gestures::classify,
                onEffect = gestures::handle,
                onTouchEnd = { onEvent(HomeEvent.TouchEnded) },
                onPointerTime = { gestures.eventTimeMs = it },
            ),
    ) {
        SurfaceShades(scene)
        ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
            ColumnPane(scene, environment, onEvent, widget, setupCards, contentDirection)
        }
        // After the column: the list fills the window, and only the sibling composed last gets a touch and stays in
        // the accessibility tree where two overlap.
        InDirection(contentDirection) { HeaderZone(scene, header, onHeaderHeight) }
        ScrimPanes(scene, atRest, onEvent)
    }
}

/**
 * A wheel or trackpad scroll down over home at rest opens the app list, as the swipe up does; once it is open the
 * column scrolls itself (accessibility-input spec rule 9).
 */
@Composable
private fun Modifier.openListOnWheel(enabled: Boolean, open: () -> Unit): Modifier = onWheelScroll { delta ->
    val opens = delta > 0f && enabled
    if (opens) open()
    opens
}

/** The launcher keys home answers while it is the surface showing (accessibility-input spec rule 5). */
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
) {
    val density = LocalDensity.current
    val state = scene.state
    val column = scene.column
    val metrics = scene.metrics
    val actions = columnActions(scene, onEvent)
    val widgetSlot = scene.gestures.widgetSlot
    val profileRows = rememberProfileRows(state, onEvent)
    // Spare room after the last row, so that the last section can also reach the top line (spec rule 15). At rest
    // the list is not in the column at all, so there is nothing to spare room for.
    val topPadding = metrics.topLine - metrics.columnStart
    column.landingLift = metrics.landingLift()
    val spare = if (column.listOpen) with(density) { (metrics.columnHeight + column.landingLift).toDp() } else 0.dp
    // One mask for the column's whole life: the scrubbed entry and the fade are read inside the rows' draw
    // scopes, so crossing a letter while scrubbing never rebuilds the item provider.
    val mask = remember(column) {
        ColumnMask(entry = {
            column.lastScrubbedEntry
        }) { 1f - column.mask.value * (1f - HomeTokens.SCRUB_DIMMED_ALPHA) }
    }
    // The rows read in the language's direction; the strip, the swipe and the plate's reach toward it stay physical.
    InDirection(contentDirection) {
        HomeColumn(
            content = ColumnContent(
                favourites = state.favouriteItems,
                sections = state.sections,
                onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
                profileRows = profileRows,
                card = leadingCard(state, onEvent, setupCards),
                showList = column.listOpen,
                widget = widget?.let { slot -> { slot(widgetSlot) } },
                suggestions = state.suggestedApps,
                dastLauncherSection = state.dastLauncherSection,
            ),
            mask = mask,
            listState = column.listState,
            environment = environment,
            contentPadding = PaddingValues(
                top = with(density) { topPadding.toDp() },
                bottom = with(density) { metrics.bottomClearance.toDp() } + spare,
            ),
            horizontalPadding = railPadding(
                thumbSide = state.preferences.thumbSide,
                stripWidth = state.preferences.railWidthDp.dp,
                thumbSideClear = with(density) { metrics.thumbSideClearance.toDp() },
                direction = contentDirection,
            ),
            userScrollEnabled = !column.masked,
            modifier = Modifier
                .padding(top = with(density) { metrics.columnStart.toDp() })
                // A landscape navigation bar or a display cutout at a side edge: the rows stay clear of it, as the rail
                // does, so neither reads over the system bar.
                .absolutePadding(
                    left = with(density) { metrics.leftInset.toDp() },
                    right = with(density) { metrics.rightInset.toDp() },
                )
                .columnFades(
                    reducedMotion = column.reducedMotion,
                    bottomInset = metrics.bottomClearance,
                    // Fade only while more list content sits below; at the end hard-clip the nav-bar inset only. Read
                    // while drawing, so reaching the end of the list does not recompose the column.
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
        // The non-gesture route to the shade (gestures spec rule 18).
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

/**
 * The column spans the window under the status bar; what scrolls up to its top edge or down to the bottom
 * [bottomInset], above the navigation bar and the action button, fades out while more content remains below.
 * With reduced motion, or when the list cannot scroll further down, the bottom edge is a hard clip only.
 */
@Composable
private fun Modifier.columnFades(reducedMotion: Boolean, bottomInset: Float, fadeBottom: () -> Boolean): Modifier {
    val density = LocalDensity.current
    val top = if (reducedMotion) 0f else with(density) { HomeTokens.TopFade.toPx() }
    val bottom = if (reducedMotion) 0f else with(density) { HomeTokens.BottomFade.toPx() }
    return then(if (top > 0f) Modifier.fadeUnderTopLine(top) else Modifier)
        .fadeAboveBottomInset(inset = bottomInset, fadeHeight = bottom, fadeWhile = fadeBottom)
}

/**
 * The one card slot above the favourites: the media card first while something plays (spec 2.6 rule 27), then the
 * not-home card while another app is home (onboarding spec rule 5), then the recently installed card. Returns null
 * when none applies so the favourites keep the column's top line.
 */
private fun leadingCard(
    state: HomeUiState.Ready,
    onEvent: (HomeEvent) -> Unit,
    setupCards: (@Composable () -> Unit)?,
): (@Composable () -> Unit)? {
    val media = state.mediaCard
    val suggestion = state.musicSuggestion
    val hasLeadingState = media != null || suggestion != null ||
        state.showNotHomeCard || state.recentlyInstalled.isNotEmpty()
    if (!hasLeadingState && setupCards == null) return null
    return {
        Column {
            media?.let { card ->
                MediaCard(
                    state = card.toCardState(),
                    onEvent = { action -> onEvent(HomeEvent.MediaCardAction(action)) },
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
            if (state.recentlyInstalled.isNotEmpty()) {
                RecentlyInstalledCard(
                    apps = state.recentlyInstalled,
                    onOpen = { onEvent(HomeEvent.AppLaunchRequested(it, bounds = null)) },
                    onAddToFavourites = { onEvent(HomeEvent.AddFavourite(it)) },
                    onDismiss = { onEvent(HomeEvent.RecentlyInstalledDismissed(it)) },
                )
            }
            setupCards?.let { cards ->
                Box(Modifier.verticalPaddingWhenShown(Spacing.Small)) { cards() }
            }
        }
    }
}

/**
 * The glance header's place: status-bar inset + 32 dp from the top, its text on the rows' 24 dp axis, straight on the
 * wallpaper (design brief section 1). It moves up with the column when it scrolls, as one list with the rows
 * (spec rule 3), and goes under the scrim while the list is open.
 */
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
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .padding(
                top = with(density) { (metrics.headerMargin + metrics.blockOffset).toDp() },
                // The header pads its own lines by this much, so its text lands on the rows' start edge.
                start = contentStart(preferences.thumbSide, preferences.stripWidthDp.dp, direction) - Spacing.Small,
                end = if (railOnStart) 0.dp else preferences.stripWidthDp.dp,
            )
            // Once scrolled off the header must not take the touches or TalkBack focus of the rows, unless the drag
            // that scrolled it is still going: unplacing it then would cut that drag short.
            .placedWhile { scene.headerAlpha() > 0f || dragging }
            // The header sits over the column and takes its touches, so a drag that starts on it scrolls the column
            // too: in a short landscape window the header is much of the screen. Outside the layer below, so the
            // header moving up with the column does not shrink the drag. Taps and long-presses stay the header's.
            .dragScrollsColumn(scene.column.listState, enabled = !scene.column.masked, interactionSource = drag)
            .graphicsLayer {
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

/** The shades under everything on the surface: the header scrim over the wallpaper, then the list scrim over both. */
@Composable
private fun SurfaceShades(scene: HomeScene) {
    ListScrimLayer(scene.scrim)
}

/** The panes that float over the scrim: the corner actions and the rail with its teach hint (parity O4). */
@Composable
private fun BoxScope.ScrimPanes(scene: HomeScene, atRest: Boolean, onEvent: (HomeEvent) -> Unit) {
    ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
        BottomCornerPanes(scene, onEvent)
        val railEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
        val railSpatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        // The rail travels in from the thumb edge it lives on and back out when a sheet takes the screen. The
        // surface pins its layout direction, so the thumb side is the physical side here in RTL too. The travel
        // is a share of the pane, which spans the surface, so it stays a short settle rather than a crossing.
        val railTravel = if (scene.state.preferences.thumbSide == ThumbSide.Right) 1 else -1
        AnimatedVisibility(
            visible = !scene.state.sheetOpen && scene.state.preferences.showRail,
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
