package dev.sebesta.dastlauncher.data.icons

import android.util.Xml
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppFilterParserTest {
    private fun parserOf(xml: String): XmlPullParser =
        Xml.newPullParser().apply { setInput(StringReader(xml)) }

    @Test
    fun `items, calendars and fallback layers are read, extensions stripped`() {
        val xml = """
            <resources>
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="mail_icon" />
              <item component="ComponentInfo{com.example.maps/.MapsActivity}" drawable="maps_icon.png" />
              <calendar component="ComponentInfo{com.example.clock/.Clock}" prefix="clock_" />
              <iconback img1="ic_back" img2="ic_back_alt" />
              <iconmask img1="ic_mask" />
              <iconupon img1="ic_upon" />
              <scale factor="0.8" />
            </resources>
        """

        val parsed = AppFilterParser.parse(parserOf(xml))

        assertEquals(2, parsed.items.size)
        assertEquals("ComponentInfo{com.example.mail/com.example.mail.Main}", parsed.items[0].component)
        assertEquals("mail_icon", parsed.items[0].drawable)
        assertEquals("maps_icon", parsed.items[1].drawable)
        assertEquals(listOf("clock_"), parsed.calendars.map { it.prefix })
        assertEquals(listOf("ic_back", "ic_back_alt"), parsed.composition?.back)
        assertEquals("ic_mask", parsed.composition?.mask)
        assertEquals("ic_upon", parsed.composition?.upon)
        assertEquals(0.8f, parsed.composition?.scale)
    }

    @Test
    fun `malformed entries are dropped one by one and the rest count`() {
        val xml = """
            <resources>
              <item drawable="no_component" />
              <item component="not-a-component" drawable="bad_component" />
              <item component="ComponentInfo{com.example.mail/}" drawable="empty_class" />
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="" />
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="good_icon" />
              <calendar component="ComponentInfo{com.example.clock/.Clock}" />
              <calendar component="junk" prefix="day_" />
            </resources>
        """

        val parsed = AppFilterParser.parse(parserOf(xml))

        assertEquals(listOf("good_icon"), parsed.items.map { it.drawable })
        assertEquals(emptyList<String>(), parsed.calendars.map { it.prefix })
        assertNull(parsed.composition)
    }

    @Test
    fun `a list without end is cut off`() {
        val xml = buildString {
            append("<resources>")
            repeat(AppFilterParser.MAX_ITEMS + 10) { append("""<item component=":CAMERA" drawable="camera"/>""") }
            append("</resources>")
        }

        assertEquals(AppFilterParser.MAX_ITEMS, AppFilterParser.parse(parserOf(xml)).items.size)
    }

    @Test
    fun `generic component keys are kept`() {
        val xml = """
            <resources>
              <item component=":CAMERA" drawable="camera_icon" />
              <item component="ComponentInfo{com.example.phone/com.example.phone.Dialer}:PHONE" drawable="phone_icon" />
            </resources>
        """
        val parsed = AppFilterParser.parse(parserOf(xml))
        assertEquals(":CAMERA", parsed.items[0].component)
        assertEquals("camera_icon", parsed.items[0].drawable)
        assertTrue(parsed.items[1].component.endsWith(":PHONE"))
    }

    @Test
    fun `a drawable list keeps the pack order once each`() {
        val xml = """
            <resources>
              <category title="Apps" />
              <item drawable="one" />
              <item drawable="two.png" />
              <item drawable="one" />
              <item drawable="" />
            </resources>
        """

        assertEquals(listOf("one", "two"), DrawableListParser.parse(parserOf(xml)))
    }
}
