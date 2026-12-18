package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.Locale

/**
 * Reading profiles and packages from the system, above all that a locked or unentitled private space is not even
 * asked. Robolectric, because a read builds the Android ICU collation for the system languages.
 */
@RunWith(RobolectricTestRunner::class)
class SnapshotReaderProfilesTest {
    private class FakePlatform : AppPlatform {
        override val ownPackageName: String = "example.launcher"
        override val supportsPrivateSpace: Boolean = true
        var profileList: List<PlatformProfile> = emptyList()
        var localeList: List<Locale> = listOf(Locale.forLanguageTag("cs"))
        val activitiesBySerial = mutableMapOf<Long, List<PlatformActivity>>()
        val activitiesByPackage = mutableMapOf<Pair<Long, String>, List<PlatformActivity>>()
        val failingSerials = mutableSetOf<Long>()
        val askedSerials = mutableListOf<Long>()

        override fun profiles(): List<PlatformProfile> = profileList

        override fun activities(profileSerial: Long, packageName: String?): List<PlatformActivity> {
            askedSerials += profileSerial
            if (profileSerial in failingSerials) throw SecurityException("cannot read")
            return if (packageName == null) {
                activitiesBySerial[profileSerial].orEmpty()
            } else {
                activitiesByPackage[profileSerial to packageName].orEmpty()
            }
        }

        override fun locales(): List<Locale> = localeList

        override fun requestQuietMode(profileSerial: Long, enabled: Boolean): Boolean = true

        override fun events(): Flow<PlatformEvent> = emptyFlow()
    }

    private fun activity(packageName: String) = PlatformActivity(
        packageName = packageName,
        activityName = "$packageName.Main",
        label = packageName,
        firstInstallTime = 0,
    )

    private val personal = PlatformProfile(serial = 0, kind = ProfileKind.Personal, isQuietModeEnabled = false)
    private val work = PlatformProfile(serial = 10, kind = ProfileKind.Work, isQuietModeEnabled = false)
    private val privateUnlocked =
        PlatformProfile(serial = 20, kind = ProfileKind.Private, isQuietModeEnabled = false)
    private val privateLocked = privateUnlocked.copy(isQuietModeEnabled = true)

    private fun platform() = FakePlatform().apply {
        activitiesBySerial[0] = listOf(activity("example.alpha"))
        activitiesBySerial[10] = listOf(activity("example.beta"))
        activitiesBySerial[20] = listOf(activity("example.secret"))
    }

    @Test
    fun `without the home role the private profile is not listed or asked`() {
        val platform = platform().apply { profileList = listOf(personal, privateUnlocked) }

        val snapshot = SnapshotReader(platform).readAll(IndexState(), isHomeApp = false, collation = null)

        assertEquals(listOf(personal), snapshot.state.profiles)
        assertEquals(listOf(0L), platform.askedSerials)
        assertEquals(emptyList<PlatformActivity>(), snapshot.state.activitiesOf(20))
    }

    @Test
    fun `a locked private space is listed but never asked and its old activities are forgotten`() {
        val platform = platform().apply { profileList = listOf(personal, privateLocked) }
        val previous = IndexState(
            profiles = listOf(personal, privateUnlocked),
            activities = mapOf(20L to listOf(activity("example.secret"))),
        )

        val snapshot = SnapshotReader(platform).readAll(previous, isHomeApp = true, collation = null)

        assertEquals(listOf(personal, privateLocked), snapshot.state.profiles)
        assertEquals(listOf(0L), platform.askedSerials)
        assertEquals(emptyList<PlatformActivity>(), snapshot.state.activitiesOf(20))
    }

    @Test
    fun `an unlocked private space is read for the home app`() {
        val platform = platform().apply { profileList = listOf(personal, privateUnlocked) }

        val snapshot = SnapshotReader(platform).readAll(IndexState(), isHomeApp = true, collation = null)

        assertEquals(listOf("example.secret"), snapshot.state.activitiesOf(20).map { it.packageName })
    }

    @Test
    fun `a missing personal profile fails the read`() {
        val platform = platform().apply { profileList = listOf(work) }

        try {
            SnapshotReader(platform).readAll(IndexState(), isHomeApp = true, collation = null)
            fail("a snapshot without the personal profile must fail")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("personal"))
        }
    }

    @Test
    fun `a personal profile listing no apps fails the read`() {
        val platform = platform().apply {
            profileList = listOf(personal)
            activitiesBySerial[0] = emptyList()
        }

        try {
            SnapshotReader(platform).readAll(IndexState(), isHomeApp = true, collation = null)
            fail("a snapshot with no personal apps must fail")
        } catch (expected: IllegalStateException) {
            assertTrue(expected.message.orEmpty().contains("no apps"))
        }
    }

    @Test
    fun `a work profile that cannot be read keeps its previous activities`() {
        val platform = platform().apply {
            profileList = listOf(personal, work)
            failingSerials += 10
        }
        val previous = IndexState(activities = mapOf(10L to listOf(activity("example.old"))))

        val snapshot = SnapshotReader(platform).readAll(previous, isHomeApp = true, collation = null)

        assertEquals(listOf("example.old"), snapshot.state.activitiesOf(10).map { it.packageName })
    }

    @Test
    fun `a paused work profile listing nothing keeps its apps and an unpaused one empties`() {
        val paused = work.copy(isQuietModeEnabled = true)
        val previous = IndexState(activities = mapOf(10L to listOf(activity("example.old"))))

        val pausedPlatform = platform().apply {
            profileList = listOf(personal, paused)
            activitiesBySerial[10] = emptyList()
        }
        val pausedSnapshot = SnapshotReader(pausedPlatform).readAll(previous, isHomeApp = true, collation = null)
        assertEquals(listOf("example.old"), pausedSnapshot.state.activitiesOf(10).map { it.packageName })

        val unpausedPlatform = platform().apply {
            profileList = listOf(personal, work)
            activitiesBySerial[10] = emptyList()
        }
        val unpausedSnapshot = SnapshotReader(unpausedPlatform).readAll(previous, isHomeApp = true, collation = null)
        assertEquals(emptyList<PlatformActivity>(), unpausedSnapshot.state.activitiesOf(10))
    }

    @Test
    fun `the collation is reused while the languages stay and rebuilt when they change`() {
        val platform = platform().apply { profileList = listOf(personal) }
        val reader = SnapshotReader(platform)
        val first = reader.readAll(IndexState(), isHomeApp = true, collation = null)

        val again = reader.readAll(first.state, isHomeApp = true, collation = first.collation)
        assertSame(first.collation, again.collation)

        platform.localeList = listOf(Locale.ENGLISH)
        val changed = reader.readAll(first.state, isHomeApp = true, collation = first.collation)
        assertEquals(listOf(Locale.ENGLISH), changed.collation.locales)
    }

    @Test
    fun `reading packages of a locked private space gives nothing and asks nothing`() {
        val platform = platform()
        val current = listOf(activity("example.secret"))

        val read = SnapshotReader(platform).readPackages(privateLocked, listOf("example.secret"), current)

        assertEquals(emptyList<PlatformActivity>(), read)
        assertEquals(emptyList<Long>(), platform.askedSerials)
    }

    @Test
    fun `reading one package replaces only that package and a removed package goes`() {
        val platform = platform().apply {
            activitiesByPackage[0L to "example.alpha"] = listOf(activity("example.alpha"))
        }
        val current = listOf(activity("example.alpha"), activity("example.beta"))

        val read = SnapshotReader(platform).readPackages(
            personal,
            listOf("example.alpha", "example.beta"),
            current,
        )

        assertEquals(listOf("example.alpha"), read.map { it.packageName })
    }

    @Test
    fun `a paused profile listing nothing for a package keeps that package as it was`() {
        val platform = platform()
        val paused = work.copy(isQuietModeEnabled = true)
        val current = listOf(activity("example.beta"), activity("example.gamma"))

        val read = SnapshotReader(platform).readPackages(paused, listOf("example.beta"), current)

        assertEquals(listOf("example.gamma", "example.beta"), read.map { it.packageName })
    }
}
