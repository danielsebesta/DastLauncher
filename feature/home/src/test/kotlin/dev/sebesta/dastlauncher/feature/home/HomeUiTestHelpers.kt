package dev.sebesta.dastlauncher.feature.home

import app.cash.turbine.ReceiveTurbine

internal suspend fun ReceiveTurbine<HomeUiState>.awaitReady(): HomeUiState.Ready =
    awaitItem().asReady()

internal fun HomeUiState.asReady(): HomeUiState.Ready = this as HomeUiState.Ready

internal fun HomeUiState.Ready.listedShortcut(): HomeShortcut =
    sections.asSequence()
        .flatMap { it.rows.asSequence() }
        .filterIsInstance<HomeListRow.Shortcut>()
        .first()
        .shortcut

internal suspend fun ReceiveTurbine<HomeUiState>.awaitListed(): HomeShortcut {
    var ready = awaitReady()
    while (ready.sections.none { section -> section.rows.any { it is HomeListRow.Shortcut } }) {
        ready = awaitReady()
    }
    return ready.listedShortcut()
}
