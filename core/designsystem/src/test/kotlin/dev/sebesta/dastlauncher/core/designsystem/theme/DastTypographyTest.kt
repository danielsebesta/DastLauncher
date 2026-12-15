package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class DastTypographyTest {
    @Test
    fun thePlatformFontKeepsTheScalesOwnFamiliesAndWeights() {
        val system = dastTypography(LauncherFont.System)
        val base = Typography()

        assertEquals(base.displayLarge.fontFamily, system.displayLarge.fontFamily)
        assertEquals(base.bodyLarge.fontFamily, system.bodyLarge.fontFamily)
        assertEquals(base.bodyLarge.fontWeight, system.bodyLarge.fontWeight)
        assertEquals(base.labelSmall.fontFamily, system.labelSmall.fontFamily)
    }

    @Test
    fun eachBundledFamilyDrawsEveryRoleInItsOwnFace() {
        val allo = dastTypography(LauncherFont.Allo)
        val jakarta = dastTypography(LauncherFont.PlusJakartaSans)

        assertNotEquals(allo.displayLarge.fontFamily, jakarta.displayLarge.fontFamily)
        assertNotEquals(allo.bodyLarge.fontFamily, jakarta.bodyLarge.fontFamily)
        assertNotEquals(allo.labelLarge.fontFamily, jakarta.labelLarge.fontFamily)
        // One face serves a whole role: the title, label and body styles share theirs.
        assertEquals(jakarta.titleMedium.fontFamily, jakarta.labelLarge.fontFamily)
        assertEquals(jakarta.bodyMedium.fontFamily, jakarta.bodyLarge.fontFamily)
    }

    @Test
    fun everyBundledRoleKeepsTheWeightAndTheTabularFiguresTheScaleAssigns() {
        listOf(LauncherFont.Allo, LauncherFont.PlusJakartaSans).forEach { font ->
            val typography = dastTypography(font)

            assertEquals(FontWeight.SemiBold, typography.displayLarge.fontWeight)
            assertEquals(FontWeight.SemiBold, typography.headlineSmall.fontWeight)
            assertEquals(FontWeight.Medium, typography.titleMedium.fontWeight)
            assertEquals(FontWeight.Medium, typography.labelLarge.fontWeight)
            assertEquals(FontWeight.Normal, typography.bodyMedium.fontWeight)
            assertEquals("tnum", typography.displayLarge.fontFeatureSettings)
            assertEquals("tnum", typography.headlineMedium.fontFeatureSettings)
        }
    }

    @Test
    fun theTextSizeMultipliesEveryRoleOfEveryFamily() {
        val base = Typography()
        LauncherFont.entries.forEach { font ->
            val scaled = dastTypography(font, FontSize.Larger)

            assertEquals(base.displayLarge.fontSize * FontSize.Larger.scale, scaled.displayLarge.fontSize)
            assertEquals(base.bodyMedium.fontSize * FontSize.Larger.scale, scaled.bodyMedium.fontSize)
            assertEquals(
                base.labelSmallEmphasized.fontSize * FontSize.Larger.scale,
                scaled.labelSmallEmphasized.fontSize,
            )
        }
    }

    @Test
    fun theGlanceClockFollowsThePublishedFamily() {
        val allo = glanceBoldClockFamily

        LauncherFontState.font = LauncherFont.PlusJakartaSans
        try {
            assertNotEquals(allo, glanceBoldClockFamily)
        } finally {
            LauncherFontState.font = LauncherFont.Allo
        }
    }
}
