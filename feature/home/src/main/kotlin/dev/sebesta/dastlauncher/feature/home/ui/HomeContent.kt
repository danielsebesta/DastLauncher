package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OverlayScrim
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.core.ui.power.ScreenOffEffect
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.feature.glance.GlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.glance.GlanceModeEnd
import dev.sebesta.dastlauncher.feature.glance.LocalGlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.home.HomeBlockEvent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeSearchTransition
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.OncePerRequest
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import dev.sebesta.dastlauncher.feature.home.returning.ReturnLayer
import kotlinx.coroutines.flow.drop
import kotlin.math.max

@Composable
internal fun HomeContent(
    state: HomeUiState.Ready,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
    covered: Boolean = false,
    returnLayer: () -> ReturnLayer = { ReturnLayer.Home },
    searchTransition: HomeSearchTransition? = null,
) {
    val reducedMotion = DastTheme.reducedMotion
    val currentOnEvent by rememberUpdatedState(onEvent)
    val scope = rememberCoroutineScope()
    val transition = searchTransition ?: remember(scope) { HomeSearchTransition(scope) }
    val entries = remember(state.sections) { railEntries(state.sections) }
    val itemIndexes = rememberHomeItemIndexes(state, widget != null, setupCards != null)
    val column = rememberHomeColumnState(state, itemIndexes, reducedMotion)
    val privateHeader = privateSpaceHeaderIndex(
        leadingItems = (if (state.hasLeadingCard(setupCards != null)) 1 else 0) +
            (if (widget != null) 1 else 0),
        favouriteCount = state.favouriteItems.size,
        sections = state.sections,
        suggestionCount = state.suggestedApps.size,
        hasWorkRow = state.workApps != null,
    )
    var privateWasLocked by remember { mutableStateOf(state.privateSpace?.isLocked != false) }
    LaunchedEffect(state.privateSpace?.isLocked, state.privateSpace == null) {
        val locked = state.privateSpace?.isLocked != false
        if (privateWasLocked && !locked && column.listOpen) column.showItem(privateHeader)
        privateWasLocked = locked
    }
    val scrim = rememberListScrim(column, reducedMotion)
    var headerHeight by rememberSaveable { mutableIntStateOf(0) }
    ListBackHandler(column, scrim)
    BackHandler(enabled = state.editingFavourites) { currentOnEvent(HomeEvent.EditFavouritesDismissed) }
    ScreenOffEffect { if (state.editingFavourites) currentOnEvent(HomeEvent.EditFavouritesDismissed) }
    LaunchedEffect(column) {
        snapshotFlow { column.atRest }.collect { currentOnEvent(HomeEvent.ColumnAtRestChanged(it)) }
    }
    LaunchedEffect(column) {
        snapshotFlow { column.listOpen }.drop(1).collect { currentOnEvent(HomeEvent.AppListOpenChanged(it)) }
    }
    HomeIconPrefetchEffect(state = state, column = column)

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        ModeAnnouncementLiveRegion(state)
        HomeReadySurface(
            state = state,
            entries = entries,
            column = column,
            scrim = scrim,
            headerHeight = headerHeight,
            onHeaderHeight = { headerHeight = it },
            onEvent = onEvent,
            currentOnEvent = currentOnEvent,
            reducedMotion = reducedMotion,
            header = header,
            widget = widget,
            setupCards = setupCards,
            searchTransition = transition,
            covered = covered,
            returnLayer = returnLayer,
            loadShortcutRowIcon = loadShortcutRowIcon,
        )
    }
}

@Composable
private fun rememberBlockOffset(shownDp: Int): MutableFloatState =
    remember(shownDp) { mutableFloatStateOf(shownDp.toFloat()) }

@Composable
private fun BoxWithConstraintsScope.HomeReadySurface(
    state: HomeUiState.Ready,
    entries: List<RailEntry>,
    column: HomeColumnState,
    scrim: ListScrim,
    headerHeight: Int,
    onHeaderHeight: (Int) -> Unit,
    onEvent: (HomeEvent) -> Unit,
    currentOnEvent: (HomeEvent) -> Unit,
    reducedMotion: Boolean,
    header: @Composable () -> Unit,
    widget: (@Composable (WidgetSlotState) -> Unit)?,
    setupCards: (@Composable () -> Unit)?,
    searchTransition: HomeSearchTransition,
    covered: Boolean,
    returnLayer: () -> ReturnLayer,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
) {
    var blockOffsetDp by rememberBlockOffset(
        shownBlockOffsetDp(state.preferences.blockOffsetDp, compactHeight = maxHeight < HomeTokens.CompactHeight),
    )
    val metrics = rememberHomeMetrics(
        width = constraints.maxWidth.toFloat(),
        height = constraints.maxHeight.toFloat(),
        entryCount = entries.size,
        preferences = state.preferences,
        headerHeight = headerHeight,
        blockOffsetDp = blockOffsetDp,
        hasActionButton = state.dastButton != null || column.showsList,
    )
    val forwardEvent = remember(column, entries, currentOnEvent) { forwardingEvents(column, entries, currentOnEvent) }
    OncePerRequest(state.homePressRequest.sequence) { state.homePressRequest.event?.let(forwardEvent) }
    val gestures =
        rememberHomeGestures(state, metrics, entries, column, reducedMotion, forwardEvent, searchTransition)
    val contentDirection = LocalLayoutDirection.current
    val modeEnd = state.modeSwitcher.glanceModeEnd()
    val menuHost = remember(gestures, column, forwardEvent, contentDirection, gestures.hasPlacedWidget, modeEnd) {
        glanceMenuHost(gestures, column, forwardEvent, contentDirection, gestures.hasPlacedWidget, modeEnd)
    }
    val columns = if (state.editingFavourites) 1 else homeColumnCount(maxWidth, maxHeight)
    val scene =
        HomeScene(state, metrics, entries, gestures, column, columns, scrim, covered, loadShortcutRowIcon, returnLayer)
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalGlanceHomeMenuHost provides menuHost,
    ) {
        HomeReadyBackdrop(state, cover = MaterialTheme.colorScheme.surface.takeIf { scrim.coversWallpaper }) {
            OverlayScrim(progress = { max(scrim.visible, searchTransition.shownProgress()) })
            Box(Modifier.matchParentSize().leavesUnder(searchTransition::shownProgress)) {
                HomeSurface(
                    scene = scene,
                    header = header,
                    widget = widget,
                    setupCards = setupCards,
                    contentDirection = contentDirection,
                    onHeaderHeight = onHeaderHeight,
                    onEvent = forwardEvent,
                )
                AnimatedBlockMoveOverlay(
                    visible = state.movingBlock,
                    metrics = metrics,
                    preferences = state.preferences,
                    offsetDp = { blockOffsetDp },
                    onOffsetChange = { blockOffsetDp = it },
                    onEvent = forwardEvent,
                )
                HomeOverlaySheets(
                    state = state,
                    contentDirection = contentDirection,
                    onEvent = forwardEvent,
                )
            }
        }
    }
}

@Composable
private fun AnimatedBlockMoveOverlay(
    visible: Boolean,
    metrics: HomeMetrics,
    preferences: HomePreferences,
    offsetDp: () -> Float,
    onOffsetChange: (Float) -> Unit,
    onEvent: (HomeEvent) -> Unit,
) {
    val blockOverlayEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(blockOverlayEffects),
        exit = fadeOut(blockOverlayEffects),
        label = "block move overlay",
    ) {
        BlockMoveOverlay(
            metrics = metrics,
            preferences = preferences,
            offsetDp = offsetDp,
            onOffsetChange = onOffsetChange,
            onEvent = onEvent,
        )
    }
}

@Composable
internal fun InDirection(direction: LayoutDirection, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
}

@Composable
private fun HomeOverlaySheets(
    state: HomeUiState.Ready,
    contentDirection: LayoutDirection,
    onEvent: (HomeEvent) -> Unit,
) {
    RetainedSheet(visible = state.homeMenuOpen) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            HomeMenuSheet(
                showWidgetsRow = true,
                onEvent = onEvent,
                onDismiss = { onEvent(HomeEvent.HomeMenuDismissed) },
                boundActions = boundHomeActions(state),
                modeSwitcher = state.modeSwitcher,
            )
        }
    }
    RetainedSheet(visible = state.modeSwitcher.open) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            ModeSwitcherSheet(
                state = state.modeSwitcher,
                onChoose = { modeId -> onEvent(HomeEvent.ModeChosen(modeId)) },
                onDismiss = { onEvent(HomeEvent.ModeSwitcherDismissed) },
                onTimer = { id, duration -> onEvent(HomeEvent.ModeChosen(id, duration)) },
            )
        }
    }
    RetainedSheet(visible = state.cornerActionsOpen) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            CornerActionsSheet(
                onEvent = onEvent,
                onDismiss = { onEvent(HomeEvent.CornerActionsDismissed) },
            )
        }
    }
    RetainedSheet(state.dastButton.takeIf { state.dastChooserOpen }) { button ->
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            DastButtonChooserSheet(state = button, onEvent = onEvent)
        }
    }
}

@Composable
private fun ModeAnnouncementLiveRegion(state: HomeUiState.Ready) {
    val announcement = state.modeAnnouncement ?: return
    val text = announcement.modeName?.let { name ->
        stringResource(R.string.home_mode_on, name)
    } ?: stringResource(R.string.home_mode_automatic)
    key(announcement.sequence) {
        Box(
            Modifier
                .size(1.dp)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    contentDescription = text
                },
        )
    }
}

private fun forwardingEvents(
    column: HomeColumnState,
    entries: List<RailEntry>,
    onEvent: (HomeEvent) -> Unit,
): (HomeEvent) -> Unit = { event ->
    when (event) {
        HomeEvent.OpenAppListRequested -> column.jumpTo(entry = 1.coerceAtMost(entries.lastIndex))
        HomeEvent.EditFavouritesRequested -> if (column.listOpen) column.returnToRest()
        HomeBlockEvent.MoveRequested -> column.returnToRest()
        else -> Unit
    }
    onEvent(event)
}

private fun glanceMenuHost(
    gestures: HomeGestures,
    column: HomeColumnState,
    onEvent: (HomeEvent) -> Unit,
    sheetDirection: LayoutDirection,
    widgetPlaced: Boolean,
    modeEnd: GlanceModeEnd?,
) = GlanceHomeMenuHost(
    onAddWidget = { onEvent(HomeEvent.AddWidgetRequested) },
    onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
    onOpenSearch = { onEvent(HomeEvent.OpenSearchRequested) },
    onLockScreen = { onEvent(HomeEvent.LockScreenRequested) },
    onGoToFavourites = { column.returnToRest() },
    onMoveResizeWidget = {
        val slot = gestures.widgetSlot.takeIf { it.bounds != null } ?: gestures.clockWidgetSlot
        slot.onLongPress?.invoke()
    },
    widgetPlaced = widgetPlaced,
    onMoveClockAndFavourites = { onEvent(HomeBlockEvent.MoveRequested) },
    clockWidgetSlot = gestures.clockWidgetSlot,
    sheetLayoutDirection = sheetDirection,
    modeEnd = modeEnd,
    onChangeMode = { onEvent(HomeEvent.ModeSwitcherRequested) },
)

@Composable
private fun rememberHomeItemIndexes(
    state: HomeUiState.Ready,
    hasWidget: Boolean,
    hasSetupCards: Boolean,
): List<Int> {
    val hasLeadingCard = state.hasLeadingCard(hasSetupCards)
    val privateItems = state.privateSpace?.let { space ->
        1 + if (state.privateSection.expanded) space.entries.size else 0
    } ?: 0
    val trailingBeforeSettings = (if (state.workApps != null) 1 else 0) + privateItems
    return remember(
        hasLeadingCard,
        hasWidget,
        state.favouriteItems.size,
        state.suggestedApps.size,
        state.sections,
        trailingBeforeSettings,
    ) {
        entryItemIndexes(
            leadingItems = (if (hasLeadingCard) 1 else 0) + (if (hasWidget) 1 else 0),
            state.favouriteItems.size,
            state.sections,
            suggestionCount = state.suggestedApps.size,
            trailingItemsBeforeSettings = trailingBeforeSettings,
        )
    }
}

private fun HomeUiState.Ready.hasLeadingCard(hasSetupCards: Boolean): Boolean =
    showNotHomeCard || mediaCard != null ||
        musicSuggestion != null || hasSetupCards
