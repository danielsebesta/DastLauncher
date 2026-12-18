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
import androidx.compose.material3.SnackbarHost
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
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OverlayScrim
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.overlayScrimColor
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.ui.ActionChipsRow
import dev.sebesta.dastlauncher.feature.search.ui.CommandConfirmDialog
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import dev.sebesta.dastlauncher.feature.search.ui.ResultEntry
import dev.sebesta.dastlauncher.feature.search.ui.ResultsList
import dev.sebesta.dastlauncher.feature.search.ui.SearchField
import dev.sebesta.dastlauncher.feature.search.ui.SearchKeyboardButton
import dev.sebesta.dastlauncher.feature.search.ui.WebPrivacyDialog
import dev.sebesta.dastlauncher.feature.search.ui.resultEntries
import dev.sebesta.dastlauncher.feature.search.ui.searchEngineLabel
import dev.sebesta.dastlauncher.feature.search.ui.text
import kotlinx.coroutines.flow.filterIsInstance

private const val FIELD_ORDER = 0f
private const val CHIPS_ORDER = 1f
private const val RESULTS_ORDER = 2f

/**
 * Search: the field, the action chips and the results, on a surface of their own.
 *
 * The field owns its text while the user types and reports every change, composing text included. [SearchUiState.text]
 * only gives the field its first text.
 *
 * @param focusRequester when given, the caller moves focus to the field, as the route does when search opens.
 * @param imeVisible when set, replaces the real IME inset. Production leaves it null and reads [WindowInsets.isImeVisible].
 */
@Composable
internal fun SearchScreen(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    imeVisible: Boolean? = null,
    contactPhotoLoader: ContactPhotoLoader? = null,
    onOpenAppOptions: (AppEntryId) -> Unit = {},
    blurred: Boolean = false,
    scrimProgress: () -> Float = { 1f },
) {
    // Not rememberTextFieldState: that saves the text in instance state, which the system may
    // persist, and rule 66 keeps the typed text in memory only. The view model re-supplies it.
    val fieldState = remember { TextFieldState(state.text) }
    val latestOnEvent by rememberUpdatedState(onEvent)
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() to (fieldState.composition != null) }
            .collect { (text, composing) -> latestOnEvent(SearchEvent.TextChanged(text, composing)) }
    }
    // Rules 1 and 5: the view model puts a key's character, or the last search's text, into the field once.
    LaunchedEffect(state.fieldText) {
        val request = state.fieldText ?: return@LaunchedEffect
        if (fieldState.text.toString() != request.text) fieldState.setTextAndPlaceCursorAtEnd(request.text)
        if (request.selectAll) fieldState.edit { selection = TextRange(0, request.text.length) }
    }
    AnnounceOpening(state.opening)
    ApplySearchSystemBars()
    val listState = rememberLazyListState()
    // Computed once per state and handed to the list, instead of once here and again there.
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
        OverlayScrim(
            scrim = overlayScrimColor(MaterialTheme.colorScheme, blurred),
            progress = scrimProgress,
        )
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
        )
    }
}

/** The field, the action chips and the results, in the order [state.fieldPosition] asks for. */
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
) {
    val ownFocus = remember { FocusRequester() }
    val requester = focusRequester ?: ownFocus
    val keyboard = LocalSoftwareKeyboardController.current
    // The field stays above the keyboard: the bottom padding is the keyboard when it is open and the
    // navigation bar when it is not, so the surface never jumps as the IME animates in (rule 2).
    Column(
        modifier = Modifier
            .searchWindowInsetsPadding()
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
        SnackbarHost(hostState = snackbarHost)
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

/**
 * Rule 40: the app that auto-launch opens is announced, so the change of window is not a surprise. It goes through the
 * view because the surface closes before a live region could be read out.
 */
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
    LaunchedEffect(state.message) {
        if (text != null) {
            host.showSnackbar(text)
            latestOnEvent(SearchEvent.MessageShown)
        }
    }
    return host
}

/** Results, with a keyboard button at the bottom end while the IME is closed. The list clears that button. */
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

/** Scrolling the results hides the keyboard; tapping the field shows it again (rule 7). */
@Composable
private fun HideKeyboardWhenListIsDragged(listState: androidx.compose.foundation.lazy.LazyListState) {
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(listState, keyboard) {
        listState.interactionSource.interactions.filterIsInstance<DragInteraction.Start>().collect { keyboard?.hide() }
    }
}
