package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

class LibraryFavouritesSourceTest {
    private val phone = appEntry("com.android.dialer", "com.android.dialer.Main", PERSONAL_SERIAL, ProfileKind.Personal)
    private val teams = appEntry("com.example.teams", "com.example.teams.Main", WORK_SERIAL, ProfileKind.Work)
    private val index = FakeAppIndexRepository(indexOf(phone, teams))
    private val store = FakeLibraryStore()
    private val source = LibraryFavouritesSource(store, index)

    @Test
    fun showsTheStoredOrder() = runTest {
        store.items.value = listOf(
            FavouriteItem.App(AppKey("com.android.dialer", "com.android.dialer.Main", StoredProfileKind.Personal)),
            FavouriteItem.App(AppKey("com.example.teams", "com.example.teams.Main", StoredProfileKind.Work)),
        )

        assertEquals(listOf(phone.id, teams.id), source.favourites.first())
    }

    @Test
    fun skipsAnAppThatIsNoLongerInstalled() = runTest {
        store.items.value = listOf(
            FavouriteItem.App(AppKey("com.example.gone", "com.example.gone.Main", StoredProfileKind.Personal)),
            FavouriteItem.App(AppKey("com.android.dialer", "com.android.dialer.Main", StoredProfileKind.Personal)),
        )

        assertEquals(listOf(phone.id), source.favourites.first())
    }

    @Test
    fun findsThePackageAgainWhenAnUpdateRenamedItsEntryPoint() = runTest {
        store.items.value = listOf(
            FavouriteItem.App(AppKey("com.android.dialer", "com.android.dialer.Old", StoredProfileKind.Personal)),
        )

        assertEquals(listOf(phone.id), source.favourites.first())
    }

    @Test
    fun aFolderIsNotAnAppRow() = runTest {
        store.items.value = listOf(FavouriteItem.Folder(id = 1))

        assertEquals(emptyList<AppEntryId>(), source.favourites.first())
    }

    @Test
    fun addingAFavouriteStoresTheAppsProfile() = runTest {
        source.setFavourite(teams.id, favourite = true)

        assertEquals(
            listOf(
                true to LibraryTarget.App(
                    AppKey("com.example.teams", "com.example.teams.Main", StoredProfileKind.Work),
                ),
            ),
            store.writes,
        )
    }

    @Test
    fun removingAFavouriteDeletesTheSameKey() = runTest {
        source.setFavourite(phone.id, favourite = false)

        assertEquals(
            listOf(
                false to LibraryTarget.App(
                    AppKey("com.android.dialer", "com.android.dialer.Main", StoredProfileKind.Personal),
                ),
            ),
            store.writes,
        )
    }

    private fun appEntry(packageName: String, activityName: String, serial: Long, kind: ProfileKind) = AppEntry(
        id = AppEntryId(packageName = packageName, activityName = activityName, profileSerial = serial),
        label = packageName,
        profileKind = kind,
        section = "A",
    )

    private fun indexOf(vararg entries: AppEntry) = AppIndex(
        status = AppIndexStatus.Ready,
        sections = listOf(AppSection(label = "A", entries = entries.toList())),
        profiles = listOf(
            AppProfile(serial = PERSONAL_SERIAL, kind = ProfileKind.Personal, isPaused = false),
            AppProfile(serial = WORK_SERIAL, kind = ProfileKind.Work, isPaused = false),
        ),
        canPauseProfiles = true,
        privateSpace = null,
    )

    private companion object {
        const val PERSONAL_SERIAL = 0L
        const val WORK_SERIAL = 10L
    }
}
