package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.core.designsystem.component.DastSnackbarHost
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.Visibility
import dev.sebesta.dastlauncher.feature.apppopup.logic.offersUndo

@Composable
internal fun PopupNoticeHost(
    notice: PopupNotice?,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val host = remember { SnackbarHostState() }
    val text = notice?.text()
    val undo = notice?.offersUndo() == true
    val undoLabel = stringResource(R.string.apppopup_undo)
    val currentEvent by rememberUpdatedState(onEvent)
    val haptics by rememberUpdatedState(rememberDastHaptics())
    LaunchedEffect(notice) {
        if (text != null) {
            if (notice.isFailure()) haptics.perform(DastHaptic.Error)
            val result = host.showSnackbar(
                message = text,
                actionLabel = if (undo) undoLabel else null,
                duration = if (undo) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) currentEvent(AppPopupEvent.Undo)
            currentEvent(AppPopupEvent.DismissNotice)
        }
    }
    DastSnackbarHost(hostState = host, modifier = modifier)
}

private fun PopupNotice.isFailure(): Boolean = when (this) {
    is PopupNotice.Unavailable, is PopupNotice.Failed, is PopupNotice.ShortcutDisabled,
    PopupNotice.ActionFailed, PopupNotice.PinFailed,
    -> true

    is PopupNotice.VisibilityChanged, PopupNotice.RemovedFromFavourites, PopupNotice.FolderDeleted,
    PopupNotice.ReplyFailed,
    -> false
}

@Composable
private fun PopupNotice.text(): String = when (this) {
    is PopupNotice.VisibilityChanged -> when (visibility) {
        Visibility.SearchOnly -> stringResource(R.string.apppopup_notice_search_only)
        Visibility.Never -> stringResource(R.string.apppopup_notice_never)
        Visibility.Shown -> stringResource(R.string.apppopup_notice_shown)
    }

    PopupNotice.RemovedFromFavourites -> stringResource(R.string.apppopup_notice_removed_favourite)

    PopupNotice.FolderDeleted -> stringResource(R.string.apppopup_notice_folder_deleted)

    is PopupNotice.Unavailable -> stringResource(R.string.apppopup_notice_unavailable, name)

    is PopupNotice.Failed -> message

    is PopupNotice.ShortcutDisabled -> message?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.apppopup_notice_shortcut_unavailable)

    PopupNotice.ActionFailed -> stringResource(R.string.apppopup_action_failed)

    PopupNotice.ReplyFailed -> stringResource(R.string.apppopup_reply_failed)

    PopupNotice.PinFailed -> stringResource(R.string.apppopup_pin_failed)
}
