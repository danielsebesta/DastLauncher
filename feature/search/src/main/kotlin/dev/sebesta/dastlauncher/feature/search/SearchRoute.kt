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
import androidx.compose.ui.graphics.CompositingStrategy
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

@Composable
fun SearchRoute(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onLeave: () -> Unit = onClose,
    initialText: String = "",
    onCommand: (SearchCommand) -> Unit = {},
    onOpenAppOptions: (AppEntryId) -> Unit = {},
    blurred: Boolean = false,
    scrimProgress: () -> Float = { 1f },
    peeking: Boolean = false,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(initialText) { viewModel.onEvent(SearchEvent.Opened(initialText)) }
    LeaveWithoutClose { viewModel.onEvent(SearchEvent.Left) }
    val latestOnLeave by rememberUpdatedState(onLeave)
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (viewModel.leaveAfterOpening()) latestOnLeave()
    }
    val reducedMotion = DastTheme.reducedMotion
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
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SearchEvent.Resumed) }

    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(focusRequester, peeking) {
        if (peeking) return@LaunchedEffect
        focusRequester.requestFocus()
        keyboard?.show()
    }

    SearchScreen(
        state = uiState,
        onEvent = viewModel::onEvent,
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.ModulateAlpha
            alpha = searchBackAlpha(backPreview.progress, reducedMotion)
        },
        focusRequester = focusRequester,
        contactPhotoLoader = viewModel.contactPhotoLoader,
        onOpenAppOptions = onOpenAppOptions,
        blurred = blurred,
        scrimProgress = scrimProgress,
    )
}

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
