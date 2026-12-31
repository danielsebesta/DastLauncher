package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.library.ShortcutKey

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
    val customIconEntryId: AppEntryId? = null,
    val isWebApp: Boolean = false,
) {
    val isDimmed: Boolean
        get() = isProfilePaused || state != ResolvedShortcut.State.Ready

    val stableKey: String
        get() = key.stableId

    val originLabel: String?
        get() = ownerLabel.takeUnless { isWebApp }

    val originEntryId: AppEntryId?
        get() = ownerEntry?.id.takeIf { profileKind == ProfileKind.Personal && !isWebApp }

    override fun toString(): String = "HomeShortcut(profileKind=$profileKind, isListed=$isListed, count=1)"
}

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

@Immutable
data class HomeSection(
    val label: String,
    val rows: List<HomeListRow>,
)

val HomeSection.entries: List<AppEntry>
    get() = rows.filterIsInstance<HomeListRow.App>().map { it.entry }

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
