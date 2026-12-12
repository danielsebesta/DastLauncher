package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent

internal class FolderControls(
    val onDismiss: () -> Unit,
    val onEvent: (AppPopupEvent) -> Unit,
    val onEditMembers: () -> Unit,
    val onDone: () -> Unit,
    val onRename: () -> Unit,
    val onAddApps: () -> Unit,
    val onDelete: () -> Unit,
)
