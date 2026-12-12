package dev.sebesta.dastlauncher.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The choice, the platform's night mode and battery saver, in every combination (design brief, section 11). */
class ResolvedThemeTest {
    private val booleans = listOf(false, true)

    private fun resolve(mode: ThemeMode, systemDark: Boolean, powerSave: Boolean) =
        resolveTheme(mode, systemDark, powerSave)

    @Test
    fun `follow system takes the platform's night mode`() {
        assertFalse(resolve(ThemeMode.System, systemDark = false, powerSave = false).darkTheme)
        assertTrue(resolve(ThemeMode.System, systemDark = true, powerSave = false).darkTheme)
    }

    @Test
    fun `follow system goes dark in battery saver even when the platform is light`() {
        val resolved = resolve(ThemeMode.System, systemDark = false, powerSave = true)

        assertTrue(resolved.darkTheme)
        assertFalse(resolved.pitchBlack)
    }

    @Test
    fun `light stays light whatever the platform and battery saver say`() {
        for (systemDark in booleans) {
            for (powerSave in booleans) {
                assertFalse(resolve(ThemeMode.Light, systemDark, powerSave).darkTheme)
            }
        }
    }

    @Test
    fun `dark stays dark whatever the platform and battery saver say`() {
        for (systemDark in booleans) {
            for (powerSave in booleans) {
                val resolved = resolve(ThemeMode.Dark, systemDark, powerSave)

                assertTrue(resolved.darkTheme)
                assertFalse(resolved.pitchBlack)
            }
        }
    }

    @Test
    fun `pure black is dark with black surfaces whatever the platform and battery saver say`() {
        for (systemDark in booleans) {
            for (powerSave in booleans) {
                val resolved = resolve(ThemeMode.PureBlack, systemDark, powerSave)

                assertTrue(resolved.darkTheme)
                assertTrue(resolved.pitchBlack)
            }
        }
    }

    @Test
    fun `only pure black has black surfaces`() {
        for (mode in ThemeMode.entries - ThemeMode.PureBlack) {
            for (systemDark in booleans) {
                for (powerSave in booleans) {
                    assertFalse(resolve(mode, systemDark, powerSave).pitchBlack)
                }
            }
        }
    }

    @Test
    fun `battery saver reduces effects in every theme and its absence never does`() {
        for (mode in ThemeMode.entries) {
            for (systemDark in booleans) {
                assertTrue(resolve(mode, systemDark, powerSave = true).reducedEffects)
                assertFalse(resolve(mode, systemDark, powerSave = false).reducedEffects)
            }
        }
    }

    @Test
    fun `a fresh install follows the system`() {
        assertEquals(ThemeMode.System, ThemeMode.entries.first())
    }
}
