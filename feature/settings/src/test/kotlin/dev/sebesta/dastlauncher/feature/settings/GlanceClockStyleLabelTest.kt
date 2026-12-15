package dev.sebesta.dastlauncher.feature.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.clockstyle.labelRes
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The Settings clock-style row names every style the glance sheet offers, in English and in Czech. */
@RunWith(RobolectricTestRunner::class)
class GlanceClockStyleLabelTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun everyStyleHasItsOwnEnglishName() = assertDistinctNames()

    @Test
    @Config(qualifiers = "cs")
    fun everyStyleHasItsOwnCzechName() = assertDistinctNames()

    @Test
    fun theSearchIndexOffersEveryStyleName() {
        val offered = SearchableSetting.GlanceClockStyle.details
        assertEquals(GlanceClockStyle.entries.map { it.labelRes() }, offered)
        assertTrue(offered.all { context.getString(it).isNotBlank() })
    }

    private fun assertDistinctNames() {
        val names = GlanceClockStyle.entries.map { context.getString(it.labelRes()) }
        assertTrue(names.all { it.isNotBlank() })
        assertEquals(GlanceClockStyle.entries.size, names.toSet().size)
    }
}
