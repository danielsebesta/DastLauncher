package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.library.ShortcutKey

/**
 * One pinned or listed shortcut as a home row: a favourite, a folder member or a row of the alphabetical
 * list. It is drawn by the same app row as an app; what differs is where a tap goes and what its sheet
 * offers, never the row's shape.
 *
 * @property label the name every surface shows: the user's custom label when there is one, otherwise the
 *   shortcut's own label. The alphabetical list files and sorts by this name, so renaming a PWA moves it,
 *   exactly as renaming an app does.
 * @property systemLabel the shortcut's own label, kept so the sheet can say what a rename resets to.
 * @property ownerLabel the owning app's name, for the sheet header and the "Open {app} sheet" action.
 * @property ownerEntry the owning app's entry when the index has one, so its App sheet can open in place;
 *   null when the package has no entry to show, and the action is then left out rather than disabled.
 * @property isListed the shortcut belongs to the alphabetical list independently of favourites (a PWA
 *   another app asked to pin). Only a listed shortcut offers "Remove from list"; a shortcut pinned from
 *   an App sheet is unpinned by "Remove from favourites" alone.
 * @property isProfilePaused the profile it lives in is paused, so the row dims like a paused work app.
 */
@Immutable
data class HomeShortcut(
    val key: ShortcutKey,
    val label: String,
    val systemLabel: String,
    val ownerLabel: String?,
    val ownerEntry: AppEntry?,
    val profileKind: ProfileKind,
    val isListed: Boolean,
    val state: ResolvedShortcut.State,
    val isProfilePaused: Boolean = false,
) {
    /** Dimmed but still tappable: disabled, missing, unavailable or in a paused profile. */
    val isDimmed: Boolean
        get() = isProfilePaused || state != ResolvedShortcut.State.Ready

    /**
     * The lazy-column key. Length-prefixed, because a shortcut id is another app's string and may contain
     * any separator a plain join would use; two different shortcuts must never share a key, or the list
     * animates one row into another. The label is not in it, so a rename keeps the row's identity.
     */
    val stableKey: String
        get() = "shortcut:${key.profile}:${key.packageName.length}:${key.packageName}" +
            ":${key.shortcutId.length}:${key.shortcutId}"

    /** A type name and a count only: a shortcut's label and id must not reach a log line. */
    override fun toString(): String = "HomeShortcut(profileKind=$profileKind, isListed=$isListed, count=1)"
}

/**
 * One row of the alphabetical list. Apps and listed shortcuts share the list, the sections and the rail;
 * the type only decides what a tap and a long-press do.
 */
@Immutable
sealed interface HomeListRow {
    val label: String
    val stableKey: String

    @Immutable
    data class App(val entry: AppEntry) : HomeListRow {
        override val label: String get() = entry.label
        override val stableKey: String
            get() = "app:${entry.id.profileSerial}:${entry.id.packageName.length}:${entry.id.packageName}" +
                ":${entry.id.activityName.length}:${entry.id.activityName}"
    }

    @Immutable
    data class Shortcut(val shortcut: HomeShortcut) : HomeListRow {
        override val label: String get() = shortcut.label
        override val stableKey: String get() = shortcut.stableKey
    }
}

/**
 * One letter of the alphabetical list with its rows in display order. This replaces the app-only
 * section type on home: a section that holds only a listed shortcut exists here and on the rail,
 * which an app-only section could never express.
 */
@Immutable
data class HomeSection(
    val label: String,
    val rows: List<HomeListRow>,
)

/** The section's app rows as entries; shortcut rows have no entry and are skipped. */
val HomeSection.entries: List<AppEntry>
    get() = rows.filterIsInstance<HomeListRow.App>().map { it.entry }

/** One member of a folder on home: an app or a pinned shortcut, in the user's order. */
@Immutable
sealed interface HomeFolderMember {
    val label: String
    val stableKey: String

    @Immutable
    data class App(val entry: AppEntry) : HomeFolderMember {
        override val label: String get() = entry.label
        override val stableKey: String get() = HomeListRow.App(entry).stableKey
    }

    @Immutable
    data class Shortcut(val shortcut: HomeShortcut) : HomeFolderMember {
        override val label: String get() = shortcut.label
        override val stableKey: String get() = shortcut.stableKey
    }
}
