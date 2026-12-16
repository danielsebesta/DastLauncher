package dev.sebesta.dastlauncher.feature.search

import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.ui.back.BackPreviewHandler
import dev.sebesta.dastlauncher.core.ui.back.rememberBackPreview
import dev.sebesta.dastlauncher.data.search.command.SearchCommand

/**
 * Search with its view model: the entry that a navigation host shows. Focus goes to the field and the keyboard opens
 * as soon as it is on screen; Back closes search. A permission card's Allow reaches the system dialog from here,
 * because only a screen can show one (section 3).
 *
 * Predictive back fades the search surface so home shows through, and a cancelled gesture fades it back in; with
 * reduced motion, or on older APIs that only deliver a completed back, the [SearchEvent.CloseRequested] commit runs
 * with no mid-gesture preview.
 *
 * @param initialText the character a hardware key typed on home before search opened, empty when it was not a key
 *   (rule 1). The last search's text comes back on its own when it is younger than thirty seconds (rule 5).
 * @param onClose called once when search should leave the screen: after a result opened, or on Back and the back arrow.
 * @param blurred whether Android currently supports the native cross-window blur.
 * @param scrimProgress the draw-phase progress of the wallpaper scrim.
 * @param onCommand called with a slash command the user confirmed (parity S12); the host decides what it does.
 */
@Composable
fun SearchRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    initialText: String = "",
    onCommand: (SearchCommand) -> Unit = {},
    onOpenAppOptions: (AppEntryId) -> Unit = {},
    blurred: Boolean = false,
    scrimProgress: () -> Float = { 1f },
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialText) { viewModel.onEvent(SearchEvent.Opened(initialText)) }
    LeaveWithoutClose { viewModel.onEvent(SearchEvent.Left) }
    val reducedMotion = DastTheme.reducedMotion
    // A committed gesture keeps its progress: the closing fade then starts from the frame the finger left, rather
    // than from a fully opaque surface for one frame. The preview leaves with the route.
    val backPreview = rememberBackPreview()
    BackPreviewHandler(backPreview) { viewModel.onEvent(SearchEvent.CloseRequested) }
    val latestOnClose by rememberUpdatedState(onClose)
    LaunchedEffect(uiState.closeRequested) {
        if (uiState.closeRequested) {
            latestOnClose()
            viewModel.onEvent(SearchEvent.CloseHandled)
        }
    }

    val latestOnCommand by rememberUpdatedState(onCommand)
    LaunchedEffect(Unit) {
        viewModel.confirmedCommands.collect { latestOnCommand(it) }
    }

    val activity = LocalActivity.current
    var askedPermission by remember { mutableStateOf("") }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // A denied permission whose rationale the system no longer offers is only grantable in the app's settings.
        val blocked = !granted && activity != null && askedPermission.isNotEmpty() &&
            !activity.shouldShowRequestPermissionRationale(askedPermission)
        viewModel.onEvent(if (blocked) SearchEvent.PermissionBlocked else SearchEvent.PermissionAnswered)
    }
    LaunchedEffect(uiState.permissionToAsk) {
        uiState.permissionToAsk?.let { permission ->
            askedPermission = permission
            permissionRequest.launch(permission)
        }
    }
    // The user can grant or take away a permission in the device settings while search stays open.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SearchEvent.Resumed) }

    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    SearchScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier.graphicsLayer {
            alpha = searchBackAlpha(backPreview.progress, reducedMotion)
        },
        focusRequester = focusRequester,
        contactPhotoLoader = viewModel.contactPhotoLoader,
        onOpenAppOptions = onOpenAppOptions,
        blurred = blurred,
        scrimProgress = scrimProgress,
    )
}

/**
 * The Home button takes search off the screen without Back or a close request, and the view model outlives it in the
 * activity, so [onLeave] tells it: otherwise the next open would treat the old text as just typed and keep it past
 * the thirty seconds of rule 5. A configuration change also disposes the route, and the text typed must survive it.
 */
@Composable
private fun LeaveWithoutClose(onLeave: () -> Unit) {
    val activity = LocalActivity.current
    val latestOnLeave by rememberUpdatedState(onLeave)
    DisposableEffect(activity) {
        onDispose {
            if (activity?.isChangingConfigurations != true) latestOnLeave()
        }
    }
}
