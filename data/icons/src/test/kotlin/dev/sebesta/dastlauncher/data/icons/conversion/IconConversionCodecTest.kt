package dev.sebesta.dastlauncher.data.icons.conversion

import dev.sebesta.dastlauncher.data.icons.choice.IconChoiceCodec
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IconConversionCodecTest {
    private val full = IconConversion(
        source = IconConversionSource.ComposedIcon,
        contrastPercent = 40,
        outlinePercent = 30,
        invert = true,
        glyphScalePercent = 120,
        backgroundTolerancePercent = 70,
        polarity = GlyphPolarity.Inverted,
    )

    @Test
    fun `neutral conversion stores nothing and stays version 2`() {
        val choice = PerAppIconChoice.BundledSymbol("mail", IconGlyphTintRole.Primary)
        val encoded = IconChoiceCodec.encode(choice)
        assertEquals("2|sym|mail|P", encoded)
        assertEquals(choice, IconChoiceCodec.decode(encoded!!))
    }

    @Test
    fun `conversion round trips on every stored kind`() {
        val choices = listOf(
            PerAppIconChoice.ConvertedAppIcon(full),
            PerAppIconChoice.PackDrawable(
                "com.example.pack",
                "com_whatsapp",
                loads = true,
                themed = true,
                conversion = full,
            ),
            PerAppIconChoice.PickedImage(loads = true, conversion = full),
            PerAppIconChoice.BundledSymbol("mail", IconGlyphTintRole.Secondary, full),
            PerAppIconChoice.Monogram("GM", IconGlyphTintRole.Tertiary, full),
        )
        for (choice in choices) {
            val encoded = IconChoiceCodec.encode(choice)
            assertTrue("encoded $encoded", encoded!!.startsWith("3|"))
            assertEquals(choice, IconChoiceCodec.decode(encoded))
        }
    }

    @Test
    fun `only changed fields are written`() {
        val segment = IconConversionCodec.encodeSegment(IconConversion(glyphScalePercent = 80))
        assertEquals("c=size=80", segment)
        assertEquals(IconConversion(glyphScalePercent = 80), IconConversionCodec.decodeSegment(segment))
        assertNull(IconConversionCodec.encodeSegment(IconConversion.NEUTRAL))
    }

    @Test
    fun `old rows decode with a neutral conversion`() {
        assertEquals(PerAppIconChoice.AppIcon, IconChoiceCodec.decode("2|platform"))
        assertEquals(PerAppIconChoice.AppIcon, IconChoiceCodec.decode("platform"))
        assertEquals(
            PerAppIconChoice.PackDrawable("pkg", "name", loads = true, themed = false),
            IconChoiceCodec.decode("2|pack|pkg|name|1|0"),
        )
        assertEquals(
            PerAppIconChoice.BundledSymbol("mail", IconGlyphTintRole.Primary),
            IconChoiceCodec.decode("2|sym|mail|P"),
        )
    }

    @Test
    fun `a reset converted icon stores no row`() {
        assertNull(IconChoiceCodec.encode(PerAppIconChoice.ConvertedAppIcon(IconConversion.NEUTRAL)))
        assertNull(IconChoiceCodec.encode(PerAppIconChoice.Automatic))
    }

    @Test
    fun `stored values are coerced into range and unknown fields ignored`() {
        val decoded = IconConversionCodec.decodeSegment("c=size=999,tol=-5,con=250,future=1,src=banana")
        assertEquals(IconConversion.MAX_GLYPH_SCALE_PERCENT, decoded.glyphScalePercent)
        assertEquals(0, decoded.backgroundTolerancePercent)
        assertEquals(IconConversion.MAX_CONTRAST_PERCENT, decoded.contrastPercent)
        assertEquals(IconConversionSource.Automatic, decoded.source)
        assertEquals(IconConversion.NEUTRAL, IconConversionCodec.decodeSegment("nonsense"))
        assertEquals(IconConversion.NEUTRAL, IconConversionCodec.decodeSegment(null))
    }

    @Test
    fun `inherit contrast is distinct from zero contrast`() {
        val inherited = IconConversionCodec.decodeSegment(
            IconConversionCodec.encodeSegment(IconConversion(outlinePercent = 10)),
        )
        assertNull(inherited.contrastPercent)
        val zero = IconConversionCodec.decodeSegment(
            IconConversionCodec.encodeSegment(IconConversion(contrastPercent = 0)),
        )
        assertEquals(0, zero.contrastPercent)
    }
}
