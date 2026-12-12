package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility

/** The one state line, in the spec's priority order. Not being the home app has no line. */
internal sealed interface StateLine {
    data object WorkPaused : StateLine

    data class Suspended(val reason: String?) : StateLine

    data object Archived : StateLine
}

internal enum class HeaderTag {
    Paused,
    Suspended,
    Archived,
    Hidden,
    New,
}

internal fun AppSheetContent.stateLine(): StateLine? = when {
    workPaused -> StateLine.WorkPaused
    suspended -> StateLine.Suspended(suspendedReason?.takeIf { it.isNotBlank() })
    archived -> StateLine.Archived
    else -> null
}

internal fun AppSheetContent.showsWidget(): Boolean {
    if (!hasWidget || profile == ProfileKind.Private) return false
    return !workPaused && !archived
}

internal fun AppSheetContent.showsNotifications(): Boolean = profile != ProfileKind.Private && !workPaused

/** Profile is spoken separately. These are the other tags, in the order they are read. */
internal fun AppSheetContent.headerTags(ownPackageName: String): List<HeaderTag> = buildList {
    if (workPaused) add(HeaderTag.Paused)
    if (suspended) add(HeaderTag.Suspended)
    if (archived) add(HeaderTag.Archived)
    // The own entry is never hidden, even when a stale hidden level still names it.
    if ((hidden || visibility != Visibility.Shown) && !isOwnEntry(ownPackageName)) add(HeaderTag.Hidden)
    if (isNew) add(HeaderTag.New)
}
