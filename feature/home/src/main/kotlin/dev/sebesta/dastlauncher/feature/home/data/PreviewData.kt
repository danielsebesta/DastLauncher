package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * Sample apps for previews and tests. Czech names file under the basic A to Z letters as the app index does, and Arabic
 * and mixed-direction labels so the right-to-left variants render real right-to-left text. The Arabic label files
 * under the Latin letter its transliteration gives, as the app index does for a script the list does not carry.
 */
internal object PreviewData {
    const val PERSONAL_SERIAL = 0L
    const val WORK_SERIAL = 10L
    const val PRIVATE_SERIAL = 11L

    private val sectionLabels = linkedMapOf(
        "A" to listOf("Alarm", "Aplikace"),
        "B" to listOf("Banka", "بريد", "Browser"),
        "C" to listOf("Calculator حاسبة 2", "Calendar", "Camera", "Chat", "Clock", "Čtečka"),
        "D" to listOf("Docs", "Drive"),
        "E" to listOf("Email"),
        "F" to listOf("Files", "Fotky"),
        "G" to listOf("Gallery"),
        "H" to listOf("Hodiny", "Hry"),
        "M" to listOf("Maps", "Messages", "Music"),
        "N" to listOf("News", "Notes"),
        "P" to listOf("Phone", "Photos"),
        "R" to listOf("Řidič"),
        "S" to listOf("Settings", "Spotify", "Šachy"),
        "T" to listOf("Tasks", "Teams", "Translate"),
        "V" to listOf("Videos"),
        "W" to listOf("Weather"),
        "Z" to listOf("Zprávy", "Žabka"),
        AppSection.OTHER to listOf("1Password"),
    )

    private const val WORK_APP = "Teams"

    fun entry(
        label: String,
        section: String,
        kind: ProfileKind = ProfileKind.Personal,
        serial: Long = PERSONAL_SERIAL,
    ) = AppEntry(
        id = AppEntryId("preview.${label.lowercase()}", "Main", serial),
        label = label,
        profileKind = kind,
        section = section,
    )

    val sections: List<AppSection> = sectionLabels.map { (section, labels) ->
        AppSection(
            label = section,
            entries = labels.map { label ->
                if (label == WORK_APP) {
                    entry(label, section, ProfileKind.Work, WORK_SERIAL)
                } else {
                    entry(label, section)
                }
            },
        )
    }

    val apps: List<AppEntry> = sections.flatMap { it.entries }

    /** A listed PWA for previews: filed under its own name, owned by the preview browser. */
    val previewShortcut = HomeShortcut(
        key = ShortcutKey("preview.browser", "preview-pwa", StoredProfileKind.Personal),
        label = "Mastodon",
        systemLabel = "Mastodon",
        ownerLabel = "Browser",
        ownerEntry = apps.first { it.label == "Browser" },
        profileKind = ProfileKind.Personal,
        isListed = true,
        state = ResolvedShortcut.State.Ready,
    )

    /** The alphabetical list as home shows it now, with the preview shortcut under M. */
    val homeSections: List<HomeSection> = sections.map { section ->
        val rows = section.entries.map { HomeListRow.App(it) as HomeListRow }
        HomeSection(
            label = section.label,
            rows = if (section.label == "M") rows + HomeListRow.Shortcut(previewShortcut) else rows,
        )
    }

    val favourites: List<AppEntry> =
        listOf("Phone", "Messages", "Browser", "Camera", "Maps", "Music").map { label ->
            apps.first { it.label == label }
        }

    val favouriteItems: List<HomeFavourite> = favourites.map(HomeFavourite::App)

    /** Sample suggestions for previews: most-used apps that are not favourites (parity H5). */
    val suggestedApps: List<AppEntry> =
        listOf("Spotify", "Weather", "Gallery").map { label -> apps.first { it.label == label } }

    private const val PREVIEW_NOW = 1_700_000_000_000L

    /** Sample recently installed apps for the "DastLauncher" section, newest first. */
    val recentlyInstalledApps: List<AppEntry> =
        listOf("Camera", "Maps", "News", "Gallery", "Chat").mapIndexed { index, label ->
            entry(label, label.first().toString()).copy(
                firstInstallTimeMillis = PREVIEW_NOW - (index + 1) * 3_600_000L,
                isNew = true,
            )
        }

    /** The sample "DastLauncher" section at the very end of the app list. */
    val dastLauncherSection = dastLauncherSection(recentlyInstalledApps)

    const val PREVIEW_FOLDER_ID = 1L

    private val previewFolder = HomeFavourite.Folder(
        id = PREVIEW_FOLDER_ID,
        name = "Work",
        members = listOf("Docs", "Drive", "Tasks").map { label ->
            HomeFolderMember.App(apps.first { it.label == label })
        },
    )

    /** The favourites with a folder of three other apps second, so it sits inside the first screen of the column. */
    val favouriteItemsWithFolder: List<HomeFavourite> =
        listOf(favouriteItems.first(), previewFolder) + favouriteItems.drop(1)

    val index = AppIndex(
        status = AppIndexStatus.Ready,
        sections = sections,
        profiles = listOf(
            AppProfile(PERSONAL_SERIAL, ProfileKind.Personal, isPaused = false),
            AppProfile(WORK_SERIAL, ProfileKind.Work, isPaused = false),
        ),
        canPauseProfiles = true,
        privateSpace = null,
    )
}
