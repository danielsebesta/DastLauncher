package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
    val atRest = scene.column.atRest && scene.state.optionsFor == null && scene.state.pausedPrompt == null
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
        HeaderZone(header, onHeaderHeight)
        SearchButtonPane(thumbSide, onEvent)
        if (scene.state.optionsFor == null) RailPane(scene)
    }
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
    val profileRows = remember(state.workApps, state.privateSpace, onEvent) {
        ProfileRows(
            workApps = state.workApps,
            privateSpace = state.privateSpace,
            onWorkPausedChange = { onEvent(HomeEvent.WorkAppsPausedChanged(it)) },
            onPrivateLockChange = { onEvent(HomeEvent.PrivateSpaceLockChanged(it)) },
        )
    }
    // The column starts a fade's height above the top line, so what scrolls past the line fades out; with reduced
    // motion it is a plain clip at the line.
    val fade = if (column.reducedMotion) 0.dp else HomeTokens.TopFade
    // Spare room after the last row, so that the last section can also reach the top line (spec rule 15).
    val spare = with(density) { metrics.columnHeight.toDp() }
    HomeColumn(
        content = ColumnContent(state.favourites, state.sections, profileRows, notHomeCard(state, onEvent)),
        mask = ColumnMask(column.lastScrubbedEntry) { 1f - column.mask.value },
        listState = column.listState,
        environment = environment,
        contentPadding = railPadding(
            thumbSide = state.preferences.thumbSide,
            stripWidth = state.preferences.stripWidthDp.dp,
            top = fade,
            bottom = with(density) { metrics.bottomInset.toDp() } + spare,
        ),
        userScrollEnabled = !column.masked,
        modifier = Modifier
            .padding(top = with(density) { metrics.topLine.toDp() } - fade)
            .then(if (fade > 0.dp) Modifier.fadeUnderTopLine(with(density) { fade.toPx() }) else Modifier)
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

/** The glance header's place. It never scrolls, and the column starts below it (spec rules 1 and 3). */
@Composable
private fun BoxScope.HeaderZone(header: @Composable () -> Unit, onHeight: (Int) -> Unit) {
    Box(
        Modifier
            .align(Alignment.TopStart)
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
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
