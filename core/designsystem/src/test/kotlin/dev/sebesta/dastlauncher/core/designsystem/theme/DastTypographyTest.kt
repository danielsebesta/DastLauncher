package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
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
            assertEquals(FontWeight.SemiBold, typography.headlineLarge.fontWeight)
            // A dialog title takes the page title's calm face, not the display face (design audit pass 2).
            assertEquals(FontWeight.Medium, typography.headlineSmall.fontWeight)
            assertEquals(typography.titleLarge.fontFamily, typography.headlineSmall.fontFamily)
            assertEquals(FontWeight.Medium, typography.titleMedium.fontWeight)
            assertEquals(FontWeight.Medium, typography.labelLarge.fontWeight)
            assertEquals(FontWeight.Normal, typography.bodyMedium.fontWeight)
            assertEquals("tnum", typography.displayLarge.fontFeatureSettings)
            assertEquals("tnum", typography.headlineMedium.fontFeatureSettings)
        }
    }

    @Test
    fun theBundledFacesReadAtMaterialsIntendedSizeWhileThePlatformFontKeepsTheStockScale() {
        val base = Typography()
        val system = dastTypography(LauncherFont.System)
        assertEquals(base.bodyLarge.fontSize, system.bodyLarge.fontSize)
        assertEquals(base.bodyLarge.letterSpacing, system.bodyLarge.letterSpacing)

        listOf(LauncherFont.Allo, LauncherFont.PlusJakartaSans).forEach { font ->
            val bundled = dastTypography(font)

            assertEquals(15.sp, bundled.bodyLarge.fontSize)
            assertEquals(15.sp, bundled.titleMedium.fontSize)
            assertEquals(20.sp, bundled.titleLarge.fontSize)
            assertEquals(0.sp, bundled.bodyLarge.letterSpacing)
            assertTrue(bundled.bodyLarge.lineHeight >= bundled.bodyLarge.fontSize)
            // The clock's and the titles' roles are left as Material sets them.
            assertEquals(base.displayMedium.fontSize, bundled.displayMedium.fontSize)
            assertEquals(base.headlineSmall.fontSize, bundled.headlineSmall.fontSize)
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
