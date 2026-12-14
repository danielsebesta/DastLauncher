package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import org.junit.Assert.assertEquals
import org.junit.Test

class FontSizeTest {
    @Test
    fun everyStepIsFoundByItsKey() {
        FontSize.entries.forEach { size ->
            assertEquals(size, FontSize.fromKey(size.key))
        }
    }

    @Test
    fun aMissingOrUnknownKeyReadsAsTheDefault() {
        assertEquals(FontSize.Default, FontSize.fromKey(null))
        assertEquals(FontSize.Default, FontSize.fromKey("huge"))
    }

    @Test
    fun theDefaultStepLeavesTheTypeScaleUntouched() {
        val base = Typography()

        assertEquals(base.bodyLarge.fontSize, base.scaled(FontSize.Default.scale).bodyLarge.fontSize)
    }

    @Test
    fun aStepMultipliesEveryStyleAndKeepsTheRest() {
        val base = Typography()
        val scaled = base.scaled(FontSize.Larger.scale)

        assertEquals(base.displayLarge.fontSize * FontSize.Larger.scale, scaled.displayLarge.fontSize)
        assertEquals(base.bodyMedium.fontSize * FontSize.Larger.scale, scaled.bodyMedium.fontSize)
        assertEquals(base.labelSmall.fontSize * FontSize.Larger.scale, scaled.labelSmall.fontSize)
        assertEquals(base.titleLargeEmphasized.fontSize * FontSize.Larger.scale, scaled.titleLargeEmphasized.fontSize)
        assertEquals(base.bodyLarge.fontWeight, scaled.bodyLarge.fontWeight)
        assertEquals(base.bodyLarge.fontFamily, scaled.bodyLarge.fontFamily)
        assertEquals(base.bodyLarge.lineHeight, scaled.bodyLarge.lineHeight)
    }
}
