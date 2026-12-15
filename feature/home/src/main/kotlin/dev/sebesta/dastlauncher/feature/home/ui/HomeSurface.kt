package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.designsystem.component.LetterBubble
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.ProvideScrimContentColors
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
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
) {
    val density = LocalDensity.current
    val viewConfiguration = LocalViewConfiguration.current
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    val swipeArm = with(density) { HomeTokens.SwipeArm.toPx() }
    val column = scene.column
    // At rest means no list behind the scrim and no sheet or popup over the column (a folder row's sheet included).
    val atRest = !column.listOpen &&
        column.atRest &&
        !scene.state.sheetOpen &&
        scene.state.pausedPrompt == null
    val searchFromColumn = !column.listState.canScrollForward
    val emptySpaceDoubleTapEnabled = scene.state.gestures.doubleTap != GestureAction.Nothing
    val rowSwipeTowardThumb = scene.state.gestures.rowSwipeTowardThumb != GestureAction.Nothing
    val rowSwipeTowardOther = scene.state.gestures.rowSwipeTowardOther != GestureAction.Nothing
    val arbiterConfig = remember(
        viewConfiguration,
        swipeArm,
        thumbSide,
        atRest,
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
        )
    }
    val environment = rowEnvironment(scene, onEvent)

    Box(
        modifier
            .fillMaxSize()
            .homeTouchArbiter(
                config = arbiterConfig,
                longPressMillis = viewConfiguration.longPressTimeoutMillis,
                classify = gestures::classify,
                onEffect = gestures::handle,
                onTouchEnd = { onEvent(HomeEvent.TouchEnded) },
                onPointerTime = { gestures.eventTimeMs = it },
            ),
    ) {
        ListScrimLayer(scene.scrim)
        ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
            ColumnPane(scene, environment, onEvent, widget, setupCards)
        }
        // After the column: the list fills the window, and only the sibling composed last gets a touch and stays in
        // the accessibility tree where two overlap.
        HeaderZone(scene, header, onHeaderHeight)
        ProvideScrimContentColors(onScrim = scene.scrim.coversWallpaper) {
            ActionButtonPane(scene, onEvent)
            if (!scene.state.sheetOpen && scene.state.preferences.showRail) RailPane(scene)
        }
    }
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
    val spare = if (column.listOpen) with(density) { metrics.columnHeight.toDp() } else 0.dp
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
        mask = ColumnMask(column.lastScrubbedEntry) { 1f - column.mask.value },
        listState = column.listState,
        environment = environment,
        contentPadding = PaddingValues(
            top = with(density) { (metrics.topLine - metrics.columnStart).toDp() },
            bottom = with(density) { metrics.bottomClearance.toDp() } + spare,
        ),
        horizontalPadding = railPadding(
            thumbSide = state.preferences.thumbSide,
            stripWidth = state.preferences.railWidthDp.dp,
        ),
        userScrollEnabled = !column.masked,
        modifier = Modifier
            .padding(top = with(density) { metrics.columnStart.toDp() })
            .columnFades(
                reducedMotion = column.reducedMotion,
                bottomInset = metrics.bottomClearance,
                // Fade only while more list content sits below; at the end hard-clip the nav-bar inset only.
                fadeBottom = column.listState.canScrollForward,
            )
            .semantics { customActions = actions },
    )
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
private fun Modifier.columnFades(reducedMotion: Boolean, bottomInset: Float, fadeBottom: Boolean): Modifier {
    val density = LocalDensity.current
    val top = if (reducedMotion) 0f else with(density) { HomeTokens.TopFade.toPx() }
    val bottom = if (reducedMotion || !fadeBottom) 0f else with(density) { HomeTokens.BottomFade.toPx() }
    return then(if (top > 0f) Modifier.fadeUnderTopLine(top) else Modifier)
        .fadeAboveBottomInset(inset = bottomInset, fadeHeight = bottom)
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
                Box(Modifier.padding(vertical = Spacing.Small)) { cards() }
            }
        }
    }
}

/**
 * The glance header's place: status-bar inset + 32 dp from the top, its text on the rows' 24 dp axis, straight on the
 * wallpaper (design brief section 1). It moves up and fades out with the first favourites when the column scrolls
 * (spec rule 3), and goes under the scrim while the list is open.
 */
@Composable
private fun BoxScope.HeaderZone(scene: HomeScene, header: @Composable () -> Unit, onHeight: (Int) -> Unit) {
    val density = LocalDensity.current
    val preferences = scene.state.preferences
    val metrics = scene.metrics
    val fadeDistance = with(density) { Sizes.HomeRowMinHeight.toPx() }
    val alpha = {
        (1f - scene.column.scrolledFromRest / fadeDistance).coerceIn(0f, 1f) * (1f - scene.scrim.visible)
    }
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    scene.gestures.headerBounds = {
        coordinates.value?.takeIf { it.isAttached && alpha() > 0f }?.boundsInWindow() ?: Rect.Zero
    }
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
            .padding(
                top = HomeTokens.HeaderTopMargin + with(density) { metrics.blockOffset.toDp() },
                // The header pads its own lines by this much, so its text lands on the rows' left edge.
                start = contentStart(preferences.thumbSide, preferences.stripWidthDp.dp) - Spacing.Small,
                end = if (preferences.thumbSide == ThumbSide.Right) preferences.stripWidthDp.dp else 0.dp,
            )
            // Once faded out the header must not take the touches or TalkBack focus of the rows scrolled under it.
            .placedWhile { alpha() > 0f }
            .graphicsLayer {
                translationY = -scene.column.scrolledFromRest.coerceAtMost(metrics.topLine)
                this.alpha = alpha()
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

/**
 * The action button in the bottom corner on the thumb side: above the navigation bar by 16 dp and 20 dp in from the
 * side edge (design brief section 3).
 */
@Composable
private fun BoxScope.ActionButtonPane(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val preferences = scene.state.preferences
    val gestures = scene.gestures
    HomeActionButton(
        tap = preferences.actionButtonTap,
        swipeUp = preferences.actionButtonSwipeUp,
        onAction = { action -> onEvent(action.toEvent()) },
        onChooseActions = { onEvent(HomeEvent.ActionButtonSettingsRequested) },
        modifier = Modifier
            .align(if (preferences.thumbSide == ThumbSide.Right) Alignment.BottomEnd else Alignment.BottomStart)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = HomeTokens.ActionButtonSideMargin, vertical = HomeTokens.ActionButtonBottomMargin)
            .onGloballyPositioned { gestures.actionButtonBounds = it.boundsInWindow() },
    )
}

private fun ActionButtonAction.toEvent(): HomeEvent = when (this) {
    ActionButtonAction.Search -> HomeEvent.OpenSearchRequested
    ActionButtonAction.Camera -> HomeEvent.CameraRequested
}

/** The rail and its bubble: one of the expressive moments, so they take the expressive motion scheme. */
@Composable
private fun RailPane(scene: HomeScene) {
    val controller = scene.gestures.controller
    ExpressiveMotion {
        AlphabetRail(
            entries = scene.entries,
            layout = scene.metrics.layout,
            controller = controller,
            committedEntry = scene.column.shownEntry,
            onJump = scene.column::jumpTo,
            restVisibility = if (scene.state.preferences.showAlphabetOnHome) {
                { 1f }
            } else {
                { scene.scrim.visible }
            },
        )
        RailLetterBubble(
            entry = scene.entries.getOrNull(controller.selectedEntry.intValue),
            layout = scene.metrics.layout,
            controller = controller,
        )
    }
}

/**
 * The bubble that names the selected entry, kept inward of the wave and above the thumb (spec rule 28). The
 * design system draws it; home only places it, by the measured size of the bubble it actually draws, so the
 * placement clamps hold for the expressive bubble at every font scale.
 */
@Composable
private fun RailLetterBubble(entry: RailEntry?, layout: RailLayout, controller: RailController) {
    val density = LocalDensity.current
    val gap = with(density) { HomeTokens.BubbleGap.toPx() }
    val lift = with(density) { HomeTokens.BubbleLift.toPx() }
    val reach = WaveReach(
        base = with(density) { HomeTokens.WaveBase.toPx() },
        deadZone = with(density) { HomeTokens.WaveDeadZone.toPx() },
        cap = with(density) { HomeTokens.WaveCap.toPx() },
        share = waveShare(DastTheme.reducedEffects),
    )
    var measured by remember { mutableStateOf(IntSize.Zero) }
    val fallbackDiameter = with(density) { Sizes.LetterBubble.toPx() }
    val diameter = if (measured == IntSize.Zero) fallbackDiameter else max(measured.width, measured.height).toFloat()
    val glyphColor = MaterialTheme.colorScheme.onPrimaryContainer

    LetterBubble(
        letter = entry?.label.orEmpty(),
        modifier = Modifier
            .offset {
                val placement = BubbleLayout.place(
                    fingerY = controller.fingerY.floatValue,
                    diameter = diameter,
                    gap = gap,
                    lift = lift,
                    waveReach = reach.at(controller.edgeDistance.floatValue),
                    layout = layout,
                )
                IntOffset(
                    (placement.centerX - diameter / 2f).roundToInt(),
                    (placement.centerY - diameter / 2f).roundToInt(),
                )
            }
            .onSizeChanged { measured = it }
            .graphicsLayer { alpha = controller.strength.value.coerceIn(0f, 1f) },
        glyph = when (entry?.kind) {
            RailEntryKind.Favourites -> {
                { StarGlyph(glyphColor) }
            }

            RailEntryKind.Settings -> {
                { GearGlyph(glyphColor) }
            }

            else -> null
        },
    )
}
