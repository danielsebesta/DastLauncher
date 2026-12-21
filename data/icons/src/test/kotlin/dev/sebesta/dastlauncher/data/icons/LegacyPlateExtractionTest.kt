package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.conversion.GlyphNormalizer
import org.junit.Assert.assertTrue
import org.junit.Test

class LegacyPlateExtractionTest {
    private val size = 96

    private fun argb(a: Int, r: Int, g: Int, b: Int): Int = (a shl 24) or (r shl 16) or (g shl 8) or b

    private fun legacyPlateWithShadowAndLogo(): IntArray = IntArray(size * size).also { pixels ->
        for (y in 14 until 84) {
            for (x in 14 until 84) pixels[y * size + x] = argb(0x50, 0, 0, 0)
        }
        for (y in 10 until 80) {
            for (x in 10 until 80) {
                val t = (x + y - 20) / 140f
                pixels[y * size + x] = argb(0xFF, (0xDD - 0x10 * t).toInt(), (0xF0 - 0x18 * t).toInt(), 0xFA)
            }
        }
        for (y in 0 until size) {
            for (x in 0 until size) {
                val distance = (x - 45) * (x - 45) + (y - 45) * (y - 45)
                if (distance in 100..256) pixels[y * size + x] = argb(0xFF, 0x1E, 0x4F, 0x9A)
            }
        }
    }

    @Test
    fun `a legacy icon drawn as a gradient plate with a shadow keeps only its logo`() {
        val alpha = DerivedGlyphExtractor.fromLegacy(legacyPlateWithShadowAndLogo(), size, size)
        val box = GlyphNormalizer.measure(alpha, size, size)

        assertTrue("usable", DerivedGlyphExtractor.isUsable(alpha, size, size))
        assertTrue("box fill ${box.boxCoverage}", box.boxCoverage < 0.82f)
        assertTrue(
            "coverage ${DerivedGlyphExtractor.coverageOf(alpha)}",
            DerivedGlyphExtractor.coverageOf(alpha) < 0.4f,
        )
    }
}
