package dev.sebesta.dastlauncher.feature.home.gesture

import dev.sebesta.dastlauncher.core.gestures.BoundAppProfile
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.home.HomeEvent

/**
 * Turns a configured home gesture action into the [HomeEvent] that carries it out (gestures spec section 2.5).
 * Returns null for [GestureAction.Nothing] and row-only actions.
 */
internal fun GestureAction.toHomeEvent(): HomeEvent? = when (this) {
    GestureAction.Nothing,
    GestureAction.OpenAppSheet,
    GestureAction.OpenAppInfo,
    -> null

    GestureAction.OpenSearch -> HomeEvent.OpenSearchRequested

    GestureAction.OpenAppList -> HomeEvent.OpenAppListRequested

    GestureAction.OpenWidgetPage -> HomeEvent.AddWidgetRequested

    GestureAction.OpenHomeMenu -> HomeEvent.HomeMenuRequested

    GestureAction.NotificationShade -> HomeEvent.NotificationShadeRequested

    GestureAction.QuickSettings -> HomeEvent.QuickSettingsRequested

    GestureAction.LockScreen -> HomeEvent.LockScreenRequested

    GestureAction.OpenSettings -> HomeEvent.OpenSettingsRequested

    is GestureAction.OpenApp -> HomeEvent.BoundAppRequested(this)
}

/** Dispatches [HomeEvent.LockScreenRequested] and [HomeEvent.BoundAppRequested] against [entries]. */
internal fun dispatchHomeBoundGesture(
    event: HomeEvent,
    entries: List<AppEntry>,
    onLockScreen: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
): Boolean = when (event) {
    HomeEvent.LockScreenRequested -> {
        onLockScreen()
        true
    }

    is HomeEvent.BoundAppRequested -> {
        findBoundApp(entries, event.action)?.let(onLaunch)
        true
    }

    else -> false
}

/** Finds the entry an [GestureAction.OpenApp] binding targets in [entries], or null when absent. */
internal fun findBoundApp(entries: List<AppEntry>, action: GestureAction.OpenApp): AppEntry? =
    entries.firstOrNull { candidate ->
        candidate.id.packageName == action.packageName &&
            candidate.id.activityName == action.activityName &&
            candidate.profileKind.toBoundProfile() == action.profile
    }

/** What an "open app" binding stores for [this]; null for a Private Space app, which is never stored. */
internal fun AppEntry.boundTarget(): GestureAction.OpenApp? =
    if (profileKind == ProfileKind.Private) {
        null
    } else {
        GestureAction.OpenApp(id.packageName, id.activityName, profileKind.toBoundProfile())
    }

private fun ProfileKind.toBoundProfile(): BoundAppProfile = when (this) {
    ProfileKind.Personal -> BoundAppProfile.Personal
    ProfileKind.Work, ProfileKind.Clone -> BoundAppProfile.Work
    ProfileKind.Private -> BoundAppProfile.Work
}
