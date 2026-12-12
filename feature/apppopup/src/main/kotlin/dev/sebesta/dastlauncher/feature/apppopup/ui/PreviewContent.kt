package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation

internal fun sampleApp(): AppSheetContent = AppSheetContent(
    entryId = "maps",
    shownName = "Maps",
    systemLabel = "Maps",
    profile = ProfileKind.Personal,
    shortcuts = listOf(
        PopupShortcut(id = "navigate", shortLabel = "Navigate", longLabel = "Navigate home", rank = 0, manifest = true),
        PopupShortcut(id = "traffic", shortLabel = "Traffic", longLabel = "Show traffic", rank = 0, manifest = false),
    ),
    creations = listOf(ShortcutCreation(id = "place", label = "Place")),
    folders = listOf(FolderSummary(id = "travel", name = "Travel", containsTarget = false)),
)

internal fun sampleAppState(): AppPopupUiState = AppPopupUiState(page = PopupPage.App(sampleApp()))
