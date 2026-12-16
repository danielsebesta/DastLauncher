package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The bar icon tone for every theme, wallpaper brightness, dim and screen: on home it follows the wallpaper under
 * the dim (and the top scrim under the status bar), never the theme; on search and under the list scrim it follows
 * that surface.
 */
class SystemBarIconsTest {
    private enum class Theme(val surface: Color) { Light(Color(0xFFFBF8FF)), Dark(Color(0xFF121318)) }

    private enum class Wallpaper(val hint: WallpaperHint) {
        Dark(WallpaperHint(listOf(Color(0xFF0A0A10)), supportsDarkText = false)),
        Stock(WallpaperHint(listOf(Color(0xFF10101C), Color(0xFFDDE1EC)), supportsDarkText = false)),
        Bright(WallpaperHint(listOf(Color(0xFFF5F6FA), Color(0xFFD9DCE0)), supportsDarkText = true)),
    }

    private enum class Screen { Home, HomeListOpen, Search }

    private data class Row(
        val theme: Theme,
        val wallpaper: Wallpaper,
        val dim: Float,
        val screen: Screen,
        val darkStatus: Boolean,
        val darkNavigation: Boolean,
    )

    private fun icons(row: Row): SystemBarIcons = when (row.screen) {
        Screen.Home -> SystemBarIcons.overWallpaper(
            hint = row.wallpaper.hint,
            dim = row.dim,
            // Home's top scrim is the opposite tone of its text: black under light text, white under dark.
            statusScrim = if (row.wallpaper == Wallpaper.Bright && row.dim < 0.5f) LIGHT_SCRIM else DARK_SCRIM,
        )

        Screen.HomeListOpen, Screen.Search -> SystemBarIcons.overSurface(row.theme.surface)
    }

    @Test
    fun `every theme, wallpaper, dim and screen gets icons that read over what is behind the bars`() {
        val table = Theme.entries.flatMap { theme ->
            listOf(
                // Home: the theme never matters; a light theme on a dark wallpaper keeps light icons (bug 3).
                Row(theme, Wallpaper.Dark, 0f, Screen.Home, darkStatus = false, darkNavigation = false),
                Row(theme, Wallpaper.Dark, 0.25f, Screen.Home, darkStatus = false, darkNavigation = false),
                Row(theme, Wallpaper.Stock, 0.39f, Screen.Home, darkStatus = false, darkNavigation = false),
                Row(theme, Wallpaper.Bright, 0f, Screen.Home, darkStatus = true, darkNavigation = true),
                Row(theme, Wallpaper.Bright, 0.25f, Screen.Home, darkStatus = true, darkNavigation = true),
                // A strong dim over a bright wallpaper turns it dark behind both bars.
                Row(theme, Wallpaper.Bright, 0.8f, Screen.Home, darkStatus = false, darkNavigation = false),
            ) + listOf(Wallpaper.Dark, Wallpaper.Stock, Wallpaper.Bright).flatMap { wallpaper ->
                listOf(0f, 0.25f, 0.8f).flatMap { dim ->
                    // Search and the open list follow their own surface whatever the wallpaper is (bug 4).
                    listOf(Screen.HomeListOpen, Screen.Search).map { screen ->
                        val light = theme == Theme.Light
                        Row(theme, wallpaper, dim, screen, darkStatus = light, darkNavigation = light)
                    }
                }
            }
        }

        table.forEach { row ->
            val icons = icons(row)
            assertEquals("status icons for $row", row.darkStatus, icons.darkStatusBarIcons)
            assertEquals("navigation icons for $row", row.darkNavigation, icons.darkNavigationBarIcons)
        }
    }

    @Test
    fun `the status bar follows the top scrim while the navigation bar follows the bare wallpaper`() {
        val grey = WallpaperHint(listOf(Color(0xFFB0B0B0)), supportsDarkText = true)

        val icons = SystemBarIcons.overWallpaper(grey, dim = 0f, statusScrim = Color.Black.copy(alpha = 0.6f))

        assertEquals(false, icons.darkStatusBarIcons)
        assertEquals(true, icons.darkNavigationBarIcons)
    }

    @Test
    fun `a wallpaper that reports no colours gets light icons`() {
        val icons = SystemBarIcons.overWallpaper(WallpaperHint.NoColors, dim = 0f, statusScrim = Color.Transparent)

        assertEquals(SystemBarIcons(darkStatusBarIcons = false, darkNavigationBarIcons = false), icons)
    }

    @Test
    fun `with no request the theme decides`() {
        assertEquals(SystemBarIcons(true, true), SystemBarIcons.forTheme(darkTheme = false))
        assertEquals(SystemBarIcons(false, false), SystemBarIcons.forTheme(darkTheme = true))
    }

    private companion object {
        val DARK_SCRIM = Color.Black.copy(alpha = 0.32f)
        val LIGHT_SCRIM = Color.White.copy(alpha = 0.32f)
    }
}
