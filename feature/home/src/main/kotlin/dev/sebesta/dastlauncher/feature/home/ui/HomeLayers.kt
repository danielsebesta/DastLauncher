package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState
import dev.sebesta.dastlauncher.feature.home.list.visibleSection

@Composable
internal fun HomeLayers(scene: HomeScene, onEvent: (HomeEvent) -> Unit, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val viewConfiguration = LocalViewConfiguration.current
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    val swipeArm = with(density) { HomeTokens.SwipeArm.toPx() }
    val atRest = scene.state.layer == ListLayerState.Home &&
        scene.state.optionsFor == null &&
        scene.state.pausedPrompt == null
    val arbiterConfig = remember(viewConfiguration, swipeArm, thumbSide, atRest) {
        ArbiterConfig(viewConfiguration.touchSlop, swipeArm, thumbSide, emptySpaceSwipes = atRest)
    }
    val environment = RowEnvironment(
        thumbSide = thumbSide,
        bounds = gestures.bounds,
        swipe = gestures.swipe,
        highlightedId = gestures.highlightedId,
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
            ),
    ) {
        val listAlpha = scene.presentation.alpha.value
        if (listAlpha < 1f) FavouritesPane(scene, environment, listAlpha, onEvent)
        if (listAlpha > 0f) AppListPane(scene, environment, listAlpha, onEvent)
        if (scene.state.optionsFor == null) RailPane(scene, onEvent)
        if (scene.state.layer == ListLayerState.Home) SearchButtonPane(thumbSide, onEvent)
    }
}

@Composable
private fun FavouritesPane(
    scene: HomeScene,
    environment: RowEnvironment,
    listAlpha: Float,
    onEvent: (HomeEvent) -> Unit,
) {
    val density = LocalDensity.current
    val openAppList = stringResource(R.string.home_action_open_app_list)
    val search = stringResource(R.string.home_action_search)
    FavouritesLayer(
        favourites = scene.state.favourites,
        environment = environment,
        contentPadding = railPadding(
            thumbSide = scene.state.preferences.thumbSide,
            stripWidth = scene.state.preferences.stripWidthDp.dp,
            top = with(density) { scene.metrics.topInset.toDp() },
            bottom = with(density) { scene.metrics.bottomInset.toDp() } + HomeTokens.RailBottomMargin,
        ),
        card = if (scene.state.showNotHomeCard) {
            {
                NotHomeCard(
                    onSetAsHome = { onEvent(HomeEvent.SetAsHomeRequested) },
                    onDismiss = { onEvent(HomeEvent.NotHomeCardDismissed) },
                )
            }
        } else {
            null
        },
        modifier = Modifier
            .graphicsLayer { alpha = 1f - listAlpha }
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction(openAppList) {
                        onEvent(HomeEvent.OpenAppListRequested)
                        true
                    },
                    CustomAccessibilityAction(search) {
                        onEvent(HomeEvent.OpenSearchRequested)
                        true
                    },
                )
            },
    )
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
private fun AppListPane(
    scene: HomeScene,
    environment: RowEnvironment,
    listAlpha: Float,
    onEvent: (HomeEvent) -> Unit,
) {
    val density = LocalDensity.current
    val state = scene.state
    val profileRows = remember(state.workApps, state.privateSpace, onEvent) {
        ProfileRows(
            workApps = state.workApps,
            privateSpace = state.privateSpace,
            onWorkPausedChange = { onEvent(HomeEvent.WorkAppsPausedChanged(it)) },
            onPrivateLockChange = { onEvent(HomeEvent.PrivateSpaceLockChanged(it)) },
        )
    }
    val presentation = scene.presentation
    val landing = with(density) { (scene.metrics.usableHeight * HomeTokens.LANDING_SHARE).toDp() }
    val spare = with(density) { scene.metrics.usableHeight.toDp() } - landing
    AppListLayer(
        sections = scene.state.sections,
        selectedSection = presentation.section,
        hideOthers = presentation.masked,
        fadeOthers = { presentation.mask.value },
        listState = presentation.listState,
        environment = environment,
        contentPadding = railPadding(
            thumbSide = scene.state.preferences.thumbSide,
            stripWidth = scene.state.preferences.stripWidthDp.dp,
            top = with(density) { scene.metrics.topInset.toDp() } + landing,
            bottom = with(density) { scene.metrics.bottomInset.toDp() } + spare,
        ),
        modifier = Modifier.graphicsLayer { alpha = listAlpha },
        profileRows = profileRows,
    )
}

@Composable
private fun RailPane(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val density = LocalDensity.current
    val controller = scene.gestures.controller
    val exclusionLimit = if (scene.state.exclusionLimited) with(density) { HomeTokens.ExclusionLimit.toPx() } else null
    AlphabetRail(
        entries = scene.entries,
        layout = scene.metrics.layout,
        controller = controller,
        committedEntry = committedEntry(scene.state.layer),
        exclusionLimit = exclusionLimit,
        onJump = { entry ->
            onEvent(HomeEvent.RailSelected(entry))
            onEvent(HomeEvent.RailReleased(entry))
        },
    )
    LetterBubble(
        entry = scene.entries.getOrNull(controller.selectedEntry.intValue),
        layout = scene.metrics.layout,
        controller = controller,
    )
}

/** Entry 0 is the home entry; sections follow it. */
private fun committedEntry(layer: ListLayerState): Int = (layer.visibleSection ?: -1) + 1
