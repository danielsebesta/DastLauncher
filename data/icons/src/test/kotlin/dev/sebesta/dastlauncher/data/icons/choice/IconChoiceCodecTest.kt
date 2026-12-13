package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IconChoiceCodecTest {
    @Test
    fun `automatic is stored as absence`() {
        assertNull(IconChoiceCodec.encode(PerAppIconChoice.Automatic))
    }

    @Test
    fun `symbol and monogram round trip in v2`() {
        val symbol = PerAppIconChoice.BundledSymbol("home", IconGlyphTintRole.Secondary)
        val mono = PerAppIconChoice.Monogram("AB", IconGlyphTintRole.Tertiary)
        assertEquals(symbol, IconChoiceCodec.decode(checkNotNull(IconChoiceCodec.encode(symbol))))
        assertEquals(mono, IconChoiceCodec.decode(checkNotNull(IconChoiceCodec.encode(mono))))
    }

    @Test
    fun `legacy v1 pack rows still decode`() {
        val legacy = IconChoiceCodec.decode("pack|com.icons|inbox|1|0")!!
        assertEquals(
            PerAppIconChoice.PackDrawable("com.icons", "inbox", loads = true, themed = false),
            legacy,
        )
    }

    @Test
    fun `invalid monograms are not encoded`() {
        assertNull(IconChoiceCodec.encode(PerAppIconChoice.Monogram("123")))
        assertNull(IconChoiceCodec.encode(PerAppIconChoice.Monogram("")))
    }
}
