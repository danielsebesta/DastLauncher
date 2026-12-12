package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.arbiter.ArbiterConfig
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/** One surface over the wallpaper: the header zone at the top, the column under it and the rail over the column. */
@Composable
internal fun HomeSurface(
    scene: HomeScene,
    header: @Composable () -> Unit,
    onHeaderHeight: (Int) -> Unit,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val viewConfiguration = LocalViewConfiguration.current
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    val swipeArm = with(density) { HomeTokens.SwipeArm.toPx() }
    val atRest = scene.column.atRest && !scene.state.sheetOpen && scene.state.pausedPrompt == null
    val arbiterConfig = remember(viewConfiguration, swipeArm, thumbSide, atRest) {
        ArbiterConfig(viewConfiguration.touchSlop, swipeArm, thumbSide, atRest = atRest)
    }
    val environment = RowEnvironment(
        thumbSide = thumbSide,
        bounds = gestures.bounds,
        swipe = gestures.swipe,
        highlighted = gestures.highlighted,
        notifications = remember(scene.state.notifications) { RowNotifications(scene.state.notifications) },
        onLaunch = { app, source -> onEvent(HomeEvent.AppLaunchRequested(app, source)) },
        onOptions = { app -> onEvent(HomeEvent.AppOptionsRequested(app)) },
        onFolder = { folderId -> onEvent(HomeFolderEvent.Opened(folderId)) },
        onRowPopup = { app, source -> onEvent(HomeEvent.RowPopupRequested(app, source)) },
    )

    Box(
        modifier
            .fillMaxSize()
            .homeTouchArbiter(
                config = arbiterConfig,
                longPressMillis = viewConfiguration.longPressTimeoutMillis,
                classify = gestures::classify,
                onEffect = gestures::handle,
                onTouchEnd = { onEvent(HomeEvent.TouchEnded) },
            ),
    ) {
        ColumnPane(scene, environment, onEvent)
        HeaderZone(scene, header, onHeaderHeight)
        SearchButtonPane(thumbSide, onEvent)
        if (!scene.state.sheetOpen) RailPane(scene)
    }
}

@Composable
private fun rememberProfileRows(state: HomeUiState.Ready, onEvent: (HomeEvent) -> Unit): ProfileRows =
    remember(state.workApps, state.privateSpace, onEvent) {
        ProfileRows(
            workApps = state.workApps,
            privateSpace = state.privateSpace,
            onWorkPausedChange = { onEvent(HomeEvent.WorkAppsPausedChanged(it)) },
            onPrivateLockChange = { onEvent(HomeEvent.PrivateSpaceLockChanged(it)) },
        )
    }

@Composable
private fun ColumnPane(scene: HomeScene, environment: RowEnvironment, onEvent: (HomeEvent) -> Unit) {
    val density = LocalDensity.current
    val state = scene.state
    val column = scene.column
    val metrics = scene.metrics
    val openAppList = stringResource(R.string.home_action_open_app_list)
    val search = stringResource(R.string.home_action_search)
    val notifications = stringResource(R.string.home_action_notifications)
    val profileRows = rememberProfileRows(state, onEvent)
    // Spare room after the last row, so that the last section can also reach the top line (spec rule 15).
    val spare = with(density) { metrics.columnHeight.toDp() }
    val listGap = with(density) {
        ColumnLines.listGap(
            minimum = HomeTokens.ListGap.toPx(),
            windowHeight = metrics.windowHeight,
            topLine = metrics.topLine,
            favouriteCount = state.favouriteItems.size,
            rowPitch = HomeTokens.RowMinHeight.toPx(),
        ).toDp()
    }
    HomeColumn(
        content = ColumnContent(
            state.favouriteItems,
            state.sections,
            profileRows,
            notHomeCard(state, onEvent),
            listGap,
        ),
        mask = ColumnMask(column.lastScrubbedEntry) { 1f - column.mask.value },
        listState = column.listState,
        environment = environment,
        contentPadding = railPadding(
            thumbSide = state.preferences.thumbSide,
            stripWidth = state.preferences.stripWidthDp.dp,
            top = with(density) { (metrics.topLine - metrics.columnStart).toDp() },
            bottom = with(density) { metrics.bottomInset.toDp() } + spare,
        ),
        userScrollEnabled = !column.masked,
        modifier = Modifier
            .padding(top = with(density) { metrics.columnStart.toDp() })
            .columnFades(column.reducedMotion, metrics.bottomInset)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(openAppList) {
                        column.jumpTo(entry = 1.coerceAtMost(scene.entries.lastIndex))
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
                )
            },
    )
}

/**
 * The column spans the window under the search button's row; what scrolls up to its top edge or down to the bottom
 * [bottomInset] fades out, and with reduced motion each is a plain clip instead.
 */
@Composable
private fun Modifier.columnFades(reducedMotion: Boolean, bottomInset: Float): Modifier {
    val density = LocalDensity.current
    val top = if (reducedMotion) 0f else with(density) { HomeTokens.TopFade.toPx() }
    val bottom = if (reducedMotion) 0f else with(density) { HomeTokens.BottomFade.toPx() }
    return then(if (top > 0f) Modifier.fadeUnderTopLine(top) else Modifier)
        .fadeAboveBottomInset(inset = bottomInset, fadeHeight = bottom)
}

private fun notHomeCard(state: HomeUiState.Ready, onEvent: (HomeEvent) -> Unit): (@Composable () -> Unit)? =
    if (state.showNotHomeCard) {
        {
            NotHomeCard(
                onSetAsHome = { onEvent(HomeEvent.SetAsHomeRequested) },
                onDismiss = { onEvent(HomeEvent.NotHomeCardDismissed) },
            )
        }
    } else {
        null
    }

/**
 * The glance header's place: directly above the first favourite and left-aligned with the rows, with bare wallpaper
 * above it. It moves up and fades out with the first favourites when the column scrolls (spec rule 3).
 */
@Composable
private fun BoxScope.HeaderZone(scene: HomeScene, header: @Composable () -> Unit, onHeight: (Int) -> Unit) {
    val density = LocalDensity.current
    val preferences = scene.state.preferences
    val metrics = scene.metrics
    val fadeDistance = with(density) { HomeTokens.RowMinHeight.toPx() }
    val gap = with(density) { HomeTokens.HeaderGap.toPx() }
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .height(with(density) { (metrics.topLine - gap).toDp() })
            .padding(
                // The header pads its own lines by this much, so its text lands on the rows' left edge.
                start = contentStart(preferences.thumbSide, preferences.stripWidthDp.dp) - Spacing.Small,
                end = if (preferences.thumbSide == ThumbSide.Right) preferences.stripWidthDp.dp else 0.dp,
            )
            .graphicsLayer {
                val scrolled = scene.column.scrolledFromRest
                translationY = -scrolled.coerceAtMost(metrics.topLine)
                alpha = (1f - scrolled / fadeDistance).coerceIn(0f, 1f)
            },
        contentAlignment = Alignment.BottomStart,
    ) {
        // The search button keeps the top corner until it moves into the header's date line (glance spec 2.1 rule 3),
        // so the header starts under it. The measured height includes that gap, so the column never starts under it.
        Box(Modifier.onSizeChanged { onHeight(it.height) }.padding(top = HomeTokens.GlanceHeaderTopGap)) { header() }
    }
}

/** At the edge away from the thumb, under the status bar. */
@Composable
private fun BoxScope.SearchButtonPane(thumbSide: ThumbSide, onEvent: (HomeEvent) -> Unit) {
    SearchButton(
        onClick = { onEvent(HomeEvent.OpenSearchRequested) },
        modifier = Modifier
            .align(if (thumbSide == ThumbSide.Right) Alignment.TopStart else Alignment.TopEnd)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(Spacing.Small),
    )
}

@Composable
private fun RailPane(scene: HomeScene) {
    val controller = scene.gestures.controller
    AlphabetRail(
        entries = scene.entries,
        layout = scene.metrics.layout,
        controller = controller,
        committedEntry = scene.column.shownEntry,
        onJump = scene.column::jumpTo,
    )
    LetterBubble(
        entry = scene.entries.getOrNull(controller.selectedEntry.intValue),
        layout = scene.metrics.layout,
        controller = controller,
    )
}
