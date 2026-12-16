package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The bar icon tone for every theme, wallpaper, dim, screen and popup or sheet: on home it follows the wallpaper under
 * the dim (and the top scrim under the status bar) with the scrim of an open popup or sheet over it, never the theme;
 * on search and under the list scrim it follows that surface.
 */
class SystemBarIconsTest {
    private enum class Theme(val surface: Color, val sheet: Color) {
        Light(surface = Color(0xFFFBF8FF), sheet = Color(0xFFEFEDF4)),
        Dark(surface = Color(0xFF121318), sheet = Color(0xFF1E1F25)),
    }

    private enum class Wallpaper(val hint: WallpaperHint) {
        Dark(WallpaperHint(listOf(Color(0xFF0A0A10)), supportsDarkText = false)),
        Stock(WallpaperHint(listOf(Color(0xFF10101C), Color(0xFFDDE1EC)), supportsDarkText = false)),
        Bright(WallpaperHint(listOf(Color(0xFFF5F6FA), Color(0xFFD9DCE0)), supportsDarkText = true)),
    }

    private enum class Screen { Home, HomeListOpen, Search }

    /** What is open over home: nothing, a centred popup (Row or Folder popup) or a modal sheet. */
    private enum class Over { Nothing, Popup, Sheet }

    private data class Row(
        val theme: Theme,
        val wallpaper: Wallpaper,
        val dim: Float,
        val screen: Screen,
        val over: Over,
        val darkStatus: Boolean,
        val darkNavigation: Boolean,
    )

    private fun icons(row: Row): SystemBarIcons {
        val backdrop = when (row.screen) {
            Screen.Home -> SystemBarBackdrop.overWallpaper(
                hint = row.wallpaper.hint,
                dim = row.dim,
                // Home's top scrim is the opposite tone of its text: black under light text, white under dark.
                statusScrim = if (row.wallpaper == Wallpaper.Bright && row.dim < 0.5f) LIGHT_SCRIM else DARK_SCRIM,
            )

            Screen.HomeListOpen, Screen.Search -> SystemBarBackdrop.overSurface(row.theme.surface)
        }
        return when (row.over) {
            Over.Nothing -> backdrop
            Over.Popup -> backdrop.under(SystemBarOverlay.scrim(POPUP_SCRIM))
            Over.Sheet -> backdrop.under(SystemBarOverlay(statusBar = POPUP_SCRIM, navigationBar = row.theme.sheet))
        }.icons()
    }

    private fun homeRows(theme: Theme): List<Row> = listOf(
        // Home: the theme never matters; a light theme on a dark wallpaper keeps light icons (bug 3).
        Row(theme, Wallpaper.Dark, 0f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Dark, 0.25f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Stock, 0.39f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Bright, 0f, Screen.Home, Over.Nothing, darkStatus = true, darkNavigation = true),
        Row(theme, Wallpaper.Bright, 0.25f, Screen.Home, Over.Nothing, darkStatus = true, darkNavigation = true),
        // A strong dim over a bright wallpaper turns it dark behind both bars.
        Row(theme, Wallpaper.Bright, 0.8f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        // A popup's scrim over a dark wallpaper keeps light icons in both bars, whatever the theme (pass 2, bug 5).
        Row(theme, Wallpaper.Dark, 0.25f, Screen.Home, Over.Popup, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Stock, 0.30f, Screen.Home, Over.Popup, darkStatus = false, darkNavigation = false),
        // Over a bright wallpaper the 32 % scrim leaves it light enough for dark icons.
        Row(theme, Wallpaper.Bright, 0f, Screen.Home, Over.Popup, darkStatus = true, darkNavigation = true),
        // A sheet: its scrim at the status bar, the sheet itself at the navigation bar.
        Row(
            theme,
            Wallpaper.Dark,
            0.25f,
            Screen.Home,
            Over.Sheet,
            darkStatus = false,
            darkNavigation = theme == Theme.Light,
        ),
        Row(
            theme,
            Wallpaper.Bright,
            0f,
            Screen.Home,
            Over.Sheet,
            darkStatus = true,
            darkNavigation = theme == Theme.Light,
        ),
    )

    private fun surfaceRows(theme: Theme): List<Row> = Wallpaper.entries.flatMap { wallpaper ->
        listOf(0f, 0.25f, 0.8f).flatMap { dim ->
            // Search and the open list follow their own surface whatever the wallpaper is (bug 4).
            listOf(Screen.HomeListOpen, Screen.Search).map { screen ->
                val light = theme == Theme.Light
                Row(theme, wallpaper, dim, screen, Over.Nothing, darkStatus = light, darkNavigation = light)
            }
        }
    }

    @Test
    fun `every theme, wallpaper, dim, screen and popup gets icons that read over what is behind the bars`() {
        val table = Theme.entries.flatMap { theme -> homeRows(theme) + surfaceRows(theme) }

        table.forEach { row ->
            val icons = icons(row)
            assertEquals("status icons for $row", row.darkStatus, icons.darkStatusBarIcons)
            assertEquals("navigation icons for $row", row.darkNavigation, icons.darkNavigationBarIcons)
        }
    }

    @Test
    fun `the status bar follows the top scrim while the navigation bar follows the bare wallpaper`() {
        val grey = WallpaperHint(listOf(Color(0xFFB0B0B0)), supportsDarkText = true)

        val icons = SystemBarBackdrop.overWallpaper(grey, dim = 0f, statusScrim = Color.Black.copy(alpha = 0.6f))
            .icons()

        assertEquals(false, icons.darkStatusBarIcons)
        assertEquals(true, icons.darkNavigationBarIcons)
    }

    @Test
    fun `a wallpaper that reports no colours gets light icons`() {
        val icons = SystemBarBackdrop.overWallpaper(WallpaperHint.NoColors, dim = 0f, statusScrim = Color.Transparent)
            .icons()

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

        // Material's scrim role at the sheet scrim's 32 %, as BottomSheetDefaults.ScrimColor draws it.
        val POPUP_SCRIM = Color.Black.copy(alpha = 0.32f)
    }
}
