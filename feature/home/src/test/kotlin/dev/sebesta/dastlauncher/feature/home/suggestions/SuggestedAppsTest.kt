package dev.sebesta.dastlauncher.feature.home.suggestions

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import java.util.Locale
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/** Parity H5: ranking, tie-breaks, the soft cap, exclusions and dismissals of the suggested apps. */
class SuggestedAppsTest {
    private val czech: Collator = Collator.getInstance(Locale.forLanguageTag("cs"))

    private fun app(label: String) = PreviewData.apps.first { it.label == label }

    private fun standing(entry: AppEntry, score: Double, lastLaunched: Long = NOW) =
        LaunchHistoryEntry(entry.libraryKey(), score, lastLaunched)

    private fun suggested(
        entries: List<AppEntry> = PreviewData.apps,
        history: List<LaunchHistoryEntry> = emptyList(),
        favouriteItems: List<HomeFavourite> = emptyList(),
        dismissedKeys: Set<AppKey> = emptySet(),
        enabled: Boolean = true,
        softCap: Int = SUGGESTED_APPS_SOFT_CAP,
    ) = suggestedApps(
        entries = entries,
        history = history,
        favouriteItems = favouriteItems,
        dismissedKeys = dismissedKeys,
        enabled = enabled,
        labelComparator = czech,
        softCap = softCap,
    )

    @Test
    fun highestScoreFirstThenMostRecent() {
        val shown = suggested(
            history = listOf(
                standing(app("Maps"), score = 2.0, lastLaunched = NOW),
                standing(app("Music"), score = 2.0, lastLaunched = NOW + 1),
                standing(app("Spotify"), score = 5.0, lastLaunched = NOW - 1),
            ),
        )

        assertEquals(listOf("Spotify", "Music", "Maps"), shown.map { it.label })
    }

    @Test
    fun equalScoresAndRecencyFallBackToTheLabelOrder() {
        val shown = suggested(
            history = listOf(
                standing(app("Chat"), score = 1.0),
                standing(app("Hry"), score = 1.0),
                standing(app("Čtečka"), score = 1.0),
            ),
        )

        // Czech collation: Červená-style words first among these, Chat after Hry because Ch follows H.
        assertEquals(listOf("Čtečka", "Hry", "Chat"), shown.map { it.label })
    }

    @Test
    fun suggestionsFillOnlyUpToTheSoftCapMinusTheFavourites() {
        val favourites = listOf("Phone", "Messages").map { HomeFavourite.App(app(it)) }
        val history = listOf("Spotify", "Weather", "Gallery", "Maps", "News", "Notes")
            .mapIndexed { index, label -> standing(app(label), score = (10 - index).toDouble()) }

        val shown = suggested(history = history, favouriteItems = favourites)

        assertEquals(SUGGESTED_APPS_SOFT_CAP - favourites.size, shown.size)
        assertEquals(listOf("Spotify", "Weather", "Gallery", "Maps"), shown.map { it.label })
    }

    @Test
    fun aFavouritesBlockAlreadyAtTheCapGetsNoSuggestions() {
        val favourites = PreviewData.favourites.map(HomeFavourite::App)

        val shown = suggested(
            history = listOf(standing(app("Spotify"), score = 9.0)),
            favouriteItems = favourites,
        )

        assertTrue(shown.isEmpty())
    }

    @Test
    fun favouritesFolderMembersHiddenPrivateAndOwnEntriesAreExcluded() {
        val folder = HomeFavourite.Folder(
            id = 7L,
            name = "Media",
            members = listOf(HomeFolderMember.App(app("Music"))),
        )
        val hidden = app("News").copy(hiddenLevel = HiddenLevel.SearchOnly)
        val never = app("Notes").copy(hiddenLevel = HiddenLevel.Never)
        val own = app("Gallery").copy(isSelf = true)
        val shown = suggested(
            entries = PreviewData.apps.map { entry ->
                when (entry.label) {
                    "News" -> hidden
                    "Notes" -> never
                    "Gallery" -> own
                    else -> entry
                }
            },
            history = listOf(
                standing(app("Music"), score = 9.0),
                standing(app("Phone"), score = 8.0),
                standing(hidden, score = 7.0),
                standing(never, score = 6.0),
                standing(own, score = 5.0),
                standing(app("Spotify"), score = 1.0),
            ),
            favouriteItems = listOf(HomeFavourite.App(app("Phone")), folder),
        )

        assertEquals(listOf("Spotify"), shown.map { it.label })
    }

    @Test
    fun aPrivateEntryIsNeverSuggestedEvenWithAHistoryRow() {
        val secret = PreviewData.entry("Secret", "S", ProfileKind.Private, PreviewData.PRIVATE_SERIAL)
        val rogue = LaunchHistoryEntry(
            AppKey("preview.secret", "Main", LibraryProfileKind.Private),
            score = 9.0,
            lastLaunchedMillis = NOW,
        )

        val shown = suggested(
            entries = PreviewData.apps + secret,
            history = listOf(rogue, standing(app("Spotify"), score = 1.0)),
        )

        assertEquals(listOf("Spotify"), shown.map { it.label })
    }

    @Test
    fun aDismissedSuggestionStaysOutAndTheNextAppTakesItsPlace() {
        val history = listOf("Spotify", "Weather", "Gallery", "Maps", "News")
            .mapIndexed { index, label -> standing(app(label), score = (10 - index).toDouble()) }

        val shown = suggested(
            history = history,
            dismissedKeys = setOf(app("Spotify").libraryKey()),
            softCap = 4,
        )

        assertEquals(listOf("Weather", "Gallery", "Maps", "News"), shown.map { it.label })
    }

    @Test
    fun turnedOffSuggestionsShowNothing() {
        assertTrue(
            suggested(history = listOf(standing(app("Spotify"), score = 9.0)), enabled = false).isEmpty(),
        )
    }

    @Test
    fun cloneCopiesOfOneAppKeepOnlyTheHighestRankedEntry() {
        // Two clone profiles of one app store under the same work library key and share one history row.
        val firstClone = PreviewData.entry("Spotify", "S", ProfileKind.Clone, serial = 42L)
        val secondClone = PreviewData.entry("Spotify", "S", ProfileKind.Clone, serial = 43L)

        val shown = suggested(
            entries = listOf(secondClone, firstClone),
            history = listOf(standing(firstClone, score = 3.0)),
        )

        assertEquals(listOf(firstClone), shown)
    }

    @Test
    fun anAppWithNoOrNoPositiveHistoryIsNeverSuggested() {
        val shown = suggested(
            history = listOf(
                standing(app("Maps"), score = 0.0),
                LaunchHistoryEntry(AppKey("gone.app", "Main", LibraryProfileKind.Personal), 9.0, NOW),
            ),
        )

        assertTrue(shown.isEmpty())
    }

    private companion object {
        const val NOW = 1_700_000_000_000L
    }
}
