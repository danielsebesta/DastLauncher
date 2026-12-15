package dev.sebesta.dastlauncher.feature.glance

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** The tap actions round-trip through the store's string form; anything unreadable keeps the target's default. */
internal class GlanceTapActionCodecTest {
    @Test
    fun `every action encodes and decodes`() {
        val actions = listOf(
            GlanceTapAction.Nothing,
            GlanceTapAction.OpenClockApp,
            GlanceTapAction.OpenCalendar,
            GlanceTapAction.OpenSearch,
            GlanceTapAction.LockScreen,
            GlanceTapAction.OpenApp("dev.example.app"),
            GlanceTapAction.OpenApp("dev.example.app", "dev.example.app.Main"),
        )

        actions.forEach { action ->
            assertEquals(action, GlanceTapActionCodec.decode(GlanceTapActionCodec.encode(action), action))
        }
    }

    @Test
    fun `an app without an activity opens the launcher activity`() {
        val decoded = GlanceTapActionCodec.decode("open_app|dev.example.app|", GlanceTapAction.OpenClockApp)

        assertEquals(GlanceTapAction.OpenApp("dev.example.app"), decoded)
        assertNull((decoded as GlanceTapAction.OpenApp).activityName)
    }

    @Test
    fun `missing blank and unknown values fall back to the default`() {
        val default = GlanceTapAction.OpenCalendar

        assertEquals(default, GlanceTapActionCodec.decode(null, default))
        assertEquals(default, GlanceTapActionCodec.decode("", default))
        assertEquals(default, GlanceTapActionCodec.decode("  ", default))
        assertEquals(default, GlanceTapActionCodec.decode("open_an_app", default))
        assertEquals(default, GlanceTapActionCodec.decode("open_app|dev.example.app", default))
        assertEquals(default, GlanceTapActionCodec.decode("open_app||Main", default))
    }
}
