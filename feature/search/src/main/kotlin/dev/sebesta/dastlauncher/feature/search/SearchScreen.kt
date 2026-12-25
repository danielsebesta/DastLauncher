package dev.sebesta.dastlauncher.feature.search

import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OverlayScrim
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import dev.sebesta.dastlauncher.feature.search.ui.ActionChipsRow
import dev.sebesta.dastlauncher.feature.search.ui.CommandConfirmDialog
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import dev.sebesta.dastlauncher.feature.search.ui.ResultEntry
import dev.sebesta.dastlauncher.feature.search.ui.ResultsList
import dev.sebesta.dastlauncher.feature.search.ui.SearchField
import dev.sebesta.dastlauncher.feature.search.ui.SearchKeyboardButton
import dev.sebesta.dastlauncher.feature.search.ui.WebPrivacyDialog
import dev.sebesta.dastlauncher.feature.search.ui.pullToClose
import dev.sebesta.dastlauncher.feature.search.ui.resultEntries
import dev.sebesta.dastlauncher.feature.search.ui.searchEngineLabel
import dev.sebesta.dastlauncher.feature.search.ui.text
import kotlinx.coroutines.flow.filterIsInstance

private const val FIELD_ORDER = 0f
private const val CHIPS_ORDER = 1f
private const val RESULTS_ORDER = 2f

@Composable
internal fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    imeVisible: Boolean? = null,
    contactPhotoLoader: ContactPhotoLoader? = null,
    onOpenAppOptions: (AppEntryId) -> Unit = {},
    openProgress: () -> Float = { 1f },
    backdrop: @Composable () -> Unit = { OverlayScrim(progress = openProgress) },
) {
    val fieldState = remember { TextFieldState(state.text) }
    val latestOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() to (fieldState.composition != null) }
            .collect { (text, composing) -> latestOnEvent(SearchEvent.TextChanged(text, composing)) }
    }
    LaunchedEffect(state.fieldText) {
        val request = state.fieldText ?: return@LaunchedEffect
        if (fieldState.text.toString() != request.text) fieldState.setTextAndPlaceCursorAtEnd(request.text)
        if (request.selectAll) fieldState.edit { selection = TextRange(0, request.text.length) }
    }
    AnnounceOpening(state.opening)
    ApplySearchSystemBars()
    val listState = rememberLazyListState()
    val entries = remember(state) { state.resultEntries(state.fieldPosition == FieldPosition.Bottom) }
    val leadKey = entries.firstOrNull()?.item?.key
    KeepResultsAtStart(listState = listState, text = state.text, leadKey = leadKey)
    HideKeyboardWhenListIsDragged(listState)
    val snackbarHost = rememberSnackbarHost(state, onEvent)

    val note = state.privacyNote
    if (note != null) {
        WebPrivacyDialog(
            engineName = searchEngineLabel(note.engineId),
            onConfirm = { onEvent(SearchEvent.PrivacyNoteConfirmed) },
            onDismiss = { onEvent(SearchEvent.PrivacyNoteDismissed) },
        )
    }
    val command = state.pendingCommand
    if (command != null) {
        CommandConfirmDialog(
            command = command,
            onConfirm = { onEvent(SearchEvent.CommandConfirmed(command)) },
            onDismiss = { onEvent(SearchEvent.CommandCancelled) },
        )
    }
    Box(modifier = modifier.fillMaxSize()) {
        backdrop()
        SearchColumn(
            state = state,
            entries = entries,
            onEvent = onEvent,
            fieldState = fieldState,
            focusRequester = focusRequester,
            listState = listState,
            snackbarHost = snackbarHost,
            imeVisible = imeVisible ?: WindowInsets.isImeVisible,
            contactPhotoLoader = contactPhotoLoader,
            onOpenAppOptions = onOpenAppOptions,
            modifier = Modifier
                .searchEntrance(openProgress)
                .pullToClose { onEvent(SearchEvent.CloseRequested) },
        )
    }
}

@Composable
private fun SearchColumn(
    state: SearchUiState,
    entries: List<ResultEntry>,
    onEvent: (SearchEvent) -> Unit,
    fieldState: TextFieldState,
    focusRequester: FocusRequester?,
    listState: LazyListState,
    snackbarHost: SnackbarHostState,
    imeVisible: Boolean,
    contactPhotoLoader: ContactPhotoLoader?,
    onOpenAppOptions: (AppEntryId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ownFocus = remember { FocusRequester() }
    val requester = focusRequester ?: ownFocus
    val keyboard = LocalSoftwareKeyboardController.current
    Column(
        modifier = modifier
            .searchWindowInsetsPadding(fieldAtBottom = state.fieldPosition == FieldPosition.Bottom)
            .semantics {
                isTraversalGroup = true
            },
    ) {
        val field = Modifier.semantics { traversalIndex = FIELD_ORDER }
        val fieldContent = @Composable {
            SearchField(
                fieldState = fieldState,
                onEnter = { onEvent(SearchEvent.EnterPressed) },
                onClose = { onEvent(SearchEvent.CloseRequested) },
                modifier = field.focusRequester(requester),
                menu = state.menu,
                onMenuEvent = onEvent,
            )
        }
        val chipsContent = @Composable {
            SearchActionChipsBar(
                chips = state.chips,
                bestMatchKey = state.bestMatchKey,
                onChipClick = { onEvent(SearchEvent.ChipClicked(it)) },
            )
        }
        val atBottom = state.fieldPosition == FieldPosition.Bottom
        if (!atBottom) {
            fieldContent()
            chipsContent()
        }
        SearchResults(
            state = state,
            entries = entries,
            onEvent = onEvent,
            listState = listState,
            imeVisible = imeVisible,
            onShowKeyboard = {
                requester.requestFocus()
                keyboard?.show()
            },
            modifier = Modifier.weight(1f),
            contactPhotoLoader = contactPhotoLoader,
            onOpenAppOptions = onOpenAppOptions,
        )
        DastSnackbarHost(hostState = snackbarHost, modifier = Modifier.align(Alignment.CenterHorizontally))
        if (atBottom) {
            chipsContent()
            fieldContent()
        }
    }
}

@Composable
private fun SearchActionChipsBar(
    chips: List<ActionChip>,
    bestMatchKey: String?,
    onChipClick: (ActionChip) -> Unit,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    RetainedAnimatedVisibility(
        value = chips.takeIf { it.isNotEmpty() },
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "search action chips",
    ) { visibleChips ->
        ActionChipsRow(
            chips = visibleChips,
            bestMatchKey = bestMatchKey,
            onClick = onChipClick,
            modifier = Modifier.semantics { traversalIndex = CHIPS_ORDER },
        )
    }
}

@Composable
@Suppress("DEPRECATION")
private fun AnnounceOpening(app: String?) {
    val view = LocalView.current
    val text = app?.let { stringResource(R.string.search_auto_launch, it) }
    LaunchedEffect(text) {
        if (text != null) view.announceForAccessibility(text)
    }
}

@Composable
private fun rememberSnackbarHost(state: SearchUiState, onEvent: (SearchEvent) -> Unit): SnackbarHostState {
    val host = remember { SnackbarHostState() }
    val text = state.message?.text()
    val latestOnEvent by rememberUpdatedState(onEvent)
    val haptics by rememberUpdatedState(rememberDastHaptics())
    LaunchedEffect(state.message) {
        if (text != null) {
            if (state.message != SearchMessage.Copied) haptics.perform(DastHaptic.Error)
            host.showSnackbar(text)
            latestOnEvent(SearchEvent.MessageShown)
        }
    }
    return host
}

@Composable
private fun SearchResults(
    state: SearchUiState,
    entries: List<ResultEntry>,
    onEvent: (SearchEvent) -> Unit,
    listState: LazyListState,
    imeVisible: Boolean,
    onShowKeyboard: () -> Unit,
    modifier: Modifier = Modifier,
    contactPhotoLoader: ContactPhotoLoader? = null,
    onOpenAppOptions: (AppEntryId) -> Unit = {},
) {
    Box(modifier = modifier) {
        val listModifier = if (imeVisible) {
            Modifier.fillMaxSize()
        } else {
            Modifier.fillMaxSize().padding(bottom = Sizes.MinTouchTarget + Spacing.Large)
        }
        ResultsList(
            state = state,
            entries = entries,
            onEvent = onEvent,
            modifier = listModifier.semantics { traversalIndex = RESULTS_ORDER },
            listState = listState,
            compactBanners = imeVisible,
            contactPhotoLoader = contactPhotoLoader,
            onOpenAppOptions = onOpenAppOptions,
        )
        SearchKeyboardButton(
            visible = !imeVisible,
            onShowKeyboard = onShowKeyboard,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(Spacing.Large),
        )
    }
}

@Composable
private fun HideKeyboardWhenListIsDragged(listState: androidx.compose.foundation.lazy.LazyListState) {
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(listState, keyboard) {
        listState.interactionSource.interactions.filterIsInstance<DragInteraction.Start>().collect { keyboard?.hide() }
    }
}
