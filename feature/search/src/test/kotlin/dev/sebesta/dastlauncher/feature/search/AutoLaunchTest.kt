package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.EntryResult
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldMatch
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.search.match.MatchTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Rule 40: what opens without Enter when auto-launch is on, and how it keeps out of the way. */
class AutoLaunchTest {
    private fun app(
        title: String,
        tier: MatchTier = MatchTier.Prefix,
        hidden: HiddenLevel = HiddenLevel.Everywhere,
        availability: Availability = Availability.Available,
    ) = EntryResult(
        SearchEntry(SearchSource.Apps, "$title/.Main", title, hidden = hidden, availability = availability),
        FieldMatch(tier, FieldRole.Shown, 0, 0, 0, emptyList()),
        usageLevel = 0,
    )

    private fun launch(previous: String, text: String, vararg apps: EntryResult, composing: Boolean = false) =
        AutoLaunch.appToLaunch(previous, text, apps.toList(), composing)

    @Test
    fun `one strong app match launches without Enter`() {
        val camera = app("Camera")

        assertEquals(camera, launch("cam", "came", camera))
    }

    @Test
    fun `it waits until the text has two characters`() {
        val camera = app("Camera")

        assertNull(launch("", "c", camera))
    }

    @Test
    fun `a text that was shortened or rewritten launches nothing`() {
        val camera = app("Camera")

        assertNull(launch("came", "cam", camera))
        assertNull(launch("camer", "kamera", camera))
    }

    @Test
    fun `two matching apps launch nothing`() {
        assertNull(launch("m", "ma", app("Maps"), app("Mail")))
    }

    @Test
    fun `a weak match never launches`() {
        val camera = app("Camera", tier = MatchTier.LettersInOrder)

        assertNull(launch("cm", "cmr", camera))
    }

    @Test
    fun `a hidden app never launches`() {
        val camera = app("Camera", hidden = HiddenLevel.SearchOnly)

        assertNull(launch("cam", "came", camera))
    }

    @Test
    fun `an app that cannot open now never launches`() {
        val camera = app("Camera", availability = Availability.Suspended)

        assertNull(launch("cam", "came", camera))
    }

    @Test
    fun `a keyboard that is still composing holds auto-launch back`() {
        val camera = app("Camera")

        assertNull(launch("cam", "came", camera, composing = true))
    }
}
