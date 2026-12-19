package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.Bitmap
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.glance.GlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.glance.LocalGlanceHomeMenuHost
import dev.sebesta.dastlauncher.feature.home.HomeBlockEvent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.rail.RailEntry
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import kotlinx.coroutines.flow.drop

/**
 * The ready home: the header zone, the favourites, the action button, the rail, the bubble, the A–Z list behind its
 * scrim, and the touch arbiter that ties them together.
 *
 * @param header the glance header, drawn at the top of the header zone; it takes no height while empty.
 * @param widget the inline widget at the start of the column; the host fills the slot state home gives it.
 */
@Composable
internal fun HomeContent(
    state: HomeUiState.Ready,
    onEvent: (HomeEvent) -> Unit,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    widget: (@Composable (WidgetSlotState) -> Unit)? = null,
    setupCards: (@Composable () -> Unit)? = null,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
) {
    val reducedMotion = DastTheme.reducedMotion
    val currentOnEvent by rememberUpdatedState(onEvent)
    val entries = remember(state.sections) { railEntries(state.sections) }
    val itemIndexes = rememberHomeItemIndexes(state, widget != null, setupCards != null)
    val column = rememberHomeColumnState(state, itemIndexes, reducedMotion)
    val privateHeader = privateSpaceHeaderIndex(
        leadingItems = (if (state.hasLeadingCard(setupCards != null)) 1 else 0) +
            (if (widget != null) 1 else 0),
        favouriteCount = state.favouriteItems.size,
        sections = state.sections,
        suggestionCount = state.suggestedApps.size,
        dastLauncherItems = state.dastLauncherSection.itemCount,
        hasWorkRow = state.workApps != null,
    )
    var privateWasLocked by remember { mutableStateOf(state.privateSpace?.isLocked != false) }
    LaunchedEffect(state.privateSpace?.isLocked, state.privateSpace == null) {
        val locked = state.privateSpace?.isLocked != false
        // Rule 51: once the profile is available, the open list moves to the section.
        if (privateWasLocked && !locked && column.listOpen) column.showItem(privateHeader)
        privateWasLocked = locked
    }
    val scrim = rememberListScrim(column.listOpen && !column.closeFade.closing, reducedMotion)
    // Saved, so that coming back to home does not draw the column over the header for a frame.
    var headerHeight by rememberSaveable { mutableIntStateOf(0) }
    ListBackHandler(column, scrim)
    // The view model reads the column's rest state for the Home-press rule and its settle (gestures rule 13).
    // Collected rather than read here, so the column leaving its start does not recompose all of home.
    LaunchedEffect(column) {
        snapshotFlow { column.atRest }.collect { currentOnEvent(HomeEvent.ColumnAtRestChanged(it)) }
    }
    // Only changes are reported: home starts with the list closed, which the view model already assumes.
    LaunchedEffect(column) {
        snapshotFlow { column.listOpen }.drop(1).collect { currentOnEvent(HomeEvent.AppListOpenChanged(it)) }
    }
    HomeIconPrefetchEffect(state = state, column = column)

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            // Exposes the test tags in [HomeTestTags] as resource IDs, which is how UiAutomator reaches the rail
            // and the app list. Set once, high in the hierarchy, as the interoperability guide asks.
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
            loadShortcutRowIcon = loadShortcutRowIcon,
        )
    }
}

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
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
) {
    // The offset on screen runs ahead of the stored one while the block is dragged.
    var blockOffsetDp by remember(state.preferences.blockOffsetDp) {
        mutableFloatStateOf(state.preferences.blockOffsetDp.toFloat())
    }
    val metrics = rememberHomeMetrics(
        width = constraints.maxWidth.toFloat(),
        height = constraints.maxHeight.toFloat(),
        entryCount = entries.size,
        preferences = state.preferences,
        headerHeight = headerHeight,
        blockOffsetDp = blockOffsetDp,
        hasActionButton = state.dastButton != null,
    )
    val forwardEvent = remember(column, entries, currentOnEvent) { forwardingEvents(column, entries, currentOnEvent) }
    val gestures = rememberHomeGestures(state, metrics, entries, column, reducedMotion, forwardEvent)
    // The language's direction: the column, the header and the sheets read in it; the surface around them does not.
    val contentDirection = LocalLayoutDirection.current
    // The host goes through a static composition local, so a new one recomposes everything under it, the glance
    // header and every visible row included. Rebuilt only when what it carries changes, not on every home state.
    val widgetPlaced = gestures.widgetSlot.bounds != null || gestures.clockWidgetSlot.bounds != null
    val menuHost = remember(gestures, column, forwardEvent, contentDirection, widgetPlaced) {
        glanceMenuHost(gestures, column, forwardEvent, contentDirection, widgetPlaced)
    }
    val scene = HomeScene(state, metrics, entries, gestures, column, scrim, loadShortcutRowIcon)
    // The thumb side is a physical edge, so the surface (rail, Dast Button, touch arbiter) is laid out left to right
    // whatever the language is; the column and the header inside it take the language's direction back (home and
    // rail spec rules 6, 24 and 38).
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalGlanceHomeMenuHost provides menuHost,
    ) {
        // The home dim keeps text legible on the wallpaper without a box behind each label (design brief 5).
        WallpaperDim(dim = state.preferences.homeDimPercent / PERCENT) {
            // The opaque list scrim: the bars follow that surface; otherwise the dimmed wallpaper. A popup or a sheet
            // over home registers its own scrim on top of this.
            ApplyHomeSystemBars(
                dim = state.preferences.homeDimPercent / PERCENT,
                statusBarScrim = state.preferences.statusBarVisible,
                cover = MaterialTheme.colorScheme.surfaceContainerLow.takeIf { scrim.coversWallpaper },
            )
            // Above the wallpaper and its dim, below the whole surface: the status-bar icons' shade (parity C10).
            StatusBarScrim(visible = state.preferences.statusBarVisible)
            HomeSurface(
                scene = scene,
                // The column, the header and the cards read in the language's direction, and so do the header's
                // sheets (through the menu host).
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
                loadShortcutRowIcon = loadShortcutRowIcon,
            )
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
        // A sibling over the whole surface, so neither the touch arbiter nor a row sees a touch meanwhile.
        BlockMoveOverlay(
            metrics = metrics,
            preferences = preferences,
            offsetDp = offsetDp,
            onOffsetChange = onOffsetChange,
            onEvent = onEvent,
        )
    }
}

/** Lays [content] out in [direction], inside the surface that home pins left to right. */
@Composable
internal fun InDirection(direction: LayoutDirection, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides direction, content = content)
}

/** The sheets over home: the empty-space long-press menu, the quick actions (X5) and the Dast Button's chooser. */
@Composable
private fun HomeOverlaySheets(
    state: HomeUiState.Ready,
    contentDirection: LayoutDirection,
    onEvent: (HomeEvent) -> Unit,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
) {
    if (state.homeMenuOpen) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            // Widgets page preference is not yet on HomePreferences; show the row so the picker
            // stays reachable (gestures r17). Gate on the page switch once home can read it.
            HomeMenuSheet(
                showWidgetsRow = true,
                onEvent = onEvent,
                onDismiss = { onEvent(HomeEvent.HomeMenuDismissed) },
                showLockScreenRow = GestureAction.LockScreen in state.gestures.actions(),
                modeSwitcher = state.modeSwitcher,
            )
        }
    }
    if (state.editingFavourites) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            // The sheet edits the user's own rows under the overlay, with the
            // honest note naming the mode that shows its own list (D5).
            EditFavouritesSheet(
                favourites = state.underlyingFavouriteItems,
                onMove = { from, to ->
                    val rows = state.underlyingFavouriteItems
                    onEvent(
                        HomeEvent.EditFavouritesMove(favouriteRowKey(rows[from]), favouriteRowKey(rows[to])),
                    )
                },
                onDismiss = { onEvent(HomeEvent.EditFavouritesDismissed) },
                loadShortcutRowIcon = loadShortcutRowIcon,
                activeModeName = state.modeSwitcher.activeModeName,
            )
        }
    }
    if (state.modeSwitcher.open) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            ModeSwitcherSheet(
                state = state.modeSwitcher,
                onChoose = { modeId -> onEvent(HomeEvent.ModeChosen(modeId)) },
                onDismiss = { onEvent(HomeEvent.ModeSwitcherDismissed) },
            )
        }
    }
    if (state.cornerActionsOpen) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            CornerActionsSheet(
                onEvent = onEvent,
                onDismiss = { onEvent(HomeEvent.CornerActionsDismissed) },
            )
        }
    }
    val button = state.dastButton
    if (state.dastChooserOpen && button != null) {
        CompositionLocalProvider(LocalLayoutDirection provides contentDirection) {
            DastButtonChooserSheet(state = button, onEvent = onEvent)
        }
    }
}

/**
 * The mode announcement live region: visually nothing, spoken once per
 * change ("Work mode on" / "Modes automatic"). Keyed by sequence so the
 * same words announce again after a later change, and polite so it never
 * interrupts the row TalkBack is reading. The snackbar is a separate live
 * region for undo and NFC notices; a mode change itself shows no snackbar.
 */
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

/** Carries out on the column what an event asks of it, and passes every event on. */
private fun forwardingEvents(
    column: HomeColumnState,
    entries: List<RailEntry>,
    onEvent: (HomeEvent) -> Unit,
): (HomeEvent) -> Unit = { event ->
    when (event) {
        // Same jump as the TalkBack "Open app list" action on the column.
        HomeEvent.OpenAppListRequested -> column.jumpTo(entry = 1.coerceAtMost(entries.lastIndex))

        // Favourites at the top line behind the Edit favourites sheet, or the block-move handle.
        HomeEvent.EditFavouritesRequested, HomeBlockEvent.MoveRequested -> column.returnToRest()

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
) = GlanceHomeMenuHost(
    onAddWidget = { onEvent(HomeEvent.AddWidgetRequested) },
    onOpenSettings = { onEvent(HomeEvent.OpenSettingsRequested) },
    onOpenSearch = { onEvent(HomeEvent.OpenSearchRequested) },
    onLockScreen = { onEvent(HomeEvent.LockScreenRequested) },
    onGoToFavourites = { column.returnToRest() },
    onMoveResizeWidget = {
        // The clock-replacing widget counts as the placed widget when no inline one is showing.
        val slot = gestures.widgetSlot.takeIf { it.bounds != null } ?: gestures.clockWidgetSlot
        slot.onLongPress?.invoke()
    },
    widgetPlaced = widgetPlaced,
    onMoveClockAndFavourites = { onEvent(HomeBlockEvent.MoveRequested) },
    clockWidgetSlot = gestures.clockWidgetSlot,
    sheetLayoutDirection = sheetDirection,
)

@Composable
private fun rememberHomeItemIndexes(
    state: HomeUiState.Ready,
    hasWidget: Boolean,
    hasSetupCards: Boolean,
): List<Int> {
    val hasLeadingCard = state.hasLeadingCard(hasSetupCards)
    // After the last letter section come the "DastLauncher" section's items, then the profile rows, then Settings.
    val privateItems = state.privateSpace?.let { space ->
        1 + if (state.privateSection.expanded) space.entries.size else 0
    } ?: 0
    val trailingBeforeSettings = (if (state.workApps != null) 1 else 0) +
        privateItems +
        state.dastLauncherSection.itemCount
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
    showNotHomeCard || recentlyInstalled.isNotEmpty() || mediaCard != null ||
        musicSuggestion != null || hasSetupCards

private const val PERCENT = 100f
