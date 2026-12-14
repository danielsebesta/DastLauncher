package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class LabelMonogramTest {
    @Test
    fun `single word uses up to two letters`() {
        assertEquals("WH", monogramFromDisplayLabel("WhatsApp", Locale.US))
        assertEquals("MA", monogramFromDisplayLabel("Maps", Locale.US))
    }

    @Test
    fun `multiple words use first letters`() {
        assertEquals("YM", monogramFromDisplayLabel("YouTube Music", Locale.US))
        assertEquals("GC", monogramFromDisplayLabel("Google Calendar", Locale.US))
    }

    @Test
    fun `leading punctuation is skipped`() {
        assertEquals("AB", monogramFromDisplayLabel("!!! Alpha Beta", Locale.US))
    }

    @Test
    fun `labels without letters fall back`() {
        assertEquals("?", monogramFromDisplayLabel("123 456", Locale.US))
        assertEquals("?", monogramFromDisplayLabel("   ", Locale.US))
    }

    @Test
    fun `accented letters uppercase with locale`() {
        assertEquals("ÉT", monogramFromDisplayLabel("École test", Locale.FRANCE))
    }

    @Test
    fun `cjk labels use visible characters`() {
        assertEquals("微信", monogramFromDisplayLabel("微信", Locale.CHINA))
        assertEquals("北天", monogramFromDisplayLabel("北京 天津", Locale.CHINA))
    }
}
