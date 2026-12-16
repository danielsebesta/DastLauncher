package dev.sebesta.dastlauncher.feature.widgets

import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.os.Process
import android.os.UserHandle
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.feature.widgets.bind.ProviderSelection
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderGroup
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetProviderItem
import dev.sebesta.dastlauncher.feature.widgets.picker.WidgetSizeHint
import dev.sebesta.dastlauncher.feature.widgets.picker.matchesWidgetQuery
import dev.sebesta.dastlauncher.feature.widgets.picker.normalizedForWidgetSearch
import dev.sebesta.dastlauncher.feature.widgets.picker.suggestWidgetGroups
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WidgetSuggestionsTest {
    // User id lives in the high bits of a uid. 10 * 100_000 is a work-profile uid, not the personal user.
    private val workProfile = UserHandle.getUserHandleForUid(WORK_PROFILE_UID)

    @Test
    fun `suggestions follow category order then label and ignore input order`() {
        val groups = listOf(
            group("Spotify", "com.spotify.music", "Playback"),
            group("Zulu Clock", "com.zulu.clockapp", "Alarm"),
            group("Weather", "com.weather.app", "Today"),
            group("Alpha Clock", "com.alpha.clockapp", "Alarm"),
        )

        val forward = suggestWidgetGroups(groups).map { it.packageName }
        val backward = suggestWidgetGroups(groups.asReversed()).map { it.packageName }

        assertEquals(forward, backward)
        assertEquals(
            listOf("com.alpha.clockapp", "com.zulu.clockapp", "com.weather.app", "com.spotify.music"),
            forward,
        )
    }

    @Test
    fun `suggestions cap at eight and a lower limit is honoured`() {
        val fits = ('A'..'I').map { letter -> group("Fit $letter", "com.fit.$letter", "Today") }
        val groups = fits + group("Spotify", "com.spotify.music", "Playback")

        val capped = suggestWidgetGroups(groups)
        assertEquals(8, capped.size)
        assertEquals("Fit A", capped.first().appLabel)
        assertEquals("Fit H", capped.last().appLabel)
        assertTrue(capped.none { it.packageName == "com.spotify.music" })
        assertEquals(6, suggestWidgetGroups(groups, limit = 6).size)
        assertEquals(8, suggestWidgetGroups(groups, limit = 100).size)
        assertTrue(suggestWidgetGroups(groups, limit = 0).isEmpty())
    }

    @Test
    fun `apps without widgets and unrecognised apps are excluded`() {
        val empty = group("Clock", "com.clock.empty", "Alarm").copy(providers = emptyList())
        val browser = group("Browser", "com.browser", "Tabs")
        val clock = group("Clock", "com.clock", "Alarm")

        assertEquals(
            listOf("com.clock"),
            suggestWidgetGroups(listOf(empty, browser, clock)).map { it.packageName },
        )
    }

    @Test
    fun `a widget named clock does not pull another app into suggestions`() {
        val shopping = group("Alza", "com.alza.shop", "Kitchen clock")
        assertTrue(suggestWidgetGroups(listOf(shopping)).isEmpty())
    }

    @Test
    fun `a known clock package is suggested when the label is not the english word`() {
        val hours = group("Hodiny", "com.google.android.deskclock", "Budík")
        assertEquals(
            listOf("com.google.android.deskclock"),
            suggestWidgetGroups(listOf(hours)).map { it.packageName },
        )
    }

    @Test
    fun `audio and video categories count as media and productivity does not`() {
        val player = group(
            "VLC",
            "org.videolan.vlc",
            "Player",
            category = ApplicationInfo.CATEGORY_AUDIO,
        )
        val files = group(
            "Files",
            "com.files.app",
            "Recent",
            category = ApplicationInfo.CATEGORY_PRODUCTIVITY,
        )

        assertEquals(listOf("org.videolan.vlc"), suggestWidgetGroups(listOf(player, files)).map { it.packageName })
    }

    @Test
    fun `the same package in two profiles stays in personal then work order`() {
        val work = group(
            "Clock",
            "com.clock",
            "Alarm",
            profile = workProfile,
            profileKind = WidgetProfileKind.Work,
        )
        val personal = group(
            "Clock",
            "com.clock",
            "Alarm",
            profile = UserHandle.getUserHandleForUid(0),
            profileKind = WidgetProfileKind.Personal,
        )

        assertEquals(
            listOf(WidgetProfileKind.Personal, WidgetProfileKind.Work),
            suggestWidgetGroups(listOf(work, personal)).map { it.profileKind },
        )
    }

    @Test
    fun `search matches app and widget names without case or accents`() {
        assertEquals("cafe", normalizedForWidgetSearch("Café"))
        assertTrue(matchesWidgetQuery("cafe", "Café", emptyList()))
        assertTrue(matchesWidgetQuery("CAFÉ", "cafe", emptyList()))
        assertTrue(matchesWidgetQuery("pocasi", "Počasí", listOf("Dnes")))
        assertTrue(matchesWidgetQuery("agenda", "Calendar", listOf("Agenda")))
        assertFalse(matchesWidgetQuery("browser", "Calendar", listOf("Agenda")))
        assertTrue(matchesWidgetQuery("  ", "Calendar", listOf("Agenda")))
        assertTrue(matchesWidgetQuery("", "Calendar", emptyList()))
    }

    @Test
    fun `search preserves marks in other scripts and folds Latin and Turkish case`() {
        assertEquals("हिन्दी", normalizedForWidgetSearch("हिन्दी"))
        assertEquals("ば", normalizedForWidgetSearch("ば"))
        assertEquals("e", normalizedForWidgetSearch("é"))
        assertEquals("isik", normalizedForWidgetSearch("Işık"))
        assertEquals(normalizedForWidgetSearch("Işık"), normalizedForWidgetSearch("ışık"))
        assertTrue(matchesWidgetQuery("हिन्दी", "हिन्दी", emptyList()))
        assertTrue(matchesWidgetQuery("ば", "ば", emptyList()))
        assertFalse(matchesWidgetQuery("は", "ば", emptyList()))
        assertTrue(matchesWidgetQuery("ışık", "Işık", emptyList()))
        assertTrue(matchesWidgetQuery("ISIK", "ışık", emptyList()))
    }

    private fun group(
        appLabel: String,
        packageName: String,
        widgetLabel: String,
        category: Int? = null,
        profile: UserHandle = Process.myUserHandle(),
        profileKind: WidgetProfileKind = WidgetProfileKind.Personal,
    ): WidgetProviderGroup {
        val info = providerInfo(ComponentName(packageName, "$packageName.Widget"))
        val item = WidgetProviderItem(
            selection = ProviderSelection(
                info = info,
                profile = profile,
                label = widgetLabel,
                heightDp = 120,
            ),
            sizeHint = WidgetSizeHint.Cells(2, 1),
        )
        return WidgetProviderGroup(
            appLabel = appLabel,
            packageName = packageName,
            profile = profile,
            profileKind = profileKind,
            providers = listOf(item),
            appCategory = category,
        )
    }

    private companion object {
        const val WORK_PROFILE_UID = 1_000_000
    }
}
