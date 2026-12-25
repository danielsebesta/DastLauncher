package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import org.junit.Assert.assertEquals
import org.junit.Test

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
        Row(theme, Wallpaper.Dark, 0f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Dark, 0.25f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Stock, 0.39f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Bright, 0f, Screen.Home, Over.Nothing, darkStatus = true, darkNavigation = true),
        Row(theme, Wallpaper.Bright, 0.25f, Screen.Home, Over.Nothing, darkStatus = true, darkNavigation = true),
        Row(theme, Wallpaper.Bright, 0.8f, Screen.Home, Over.Nothing, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Dark, 0.25f, Screen.Home, Over.Popup, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Stock, 0.30f, Screen.Home, Over.Popup, darkStatus = false, darkNavigation = false),
        Row(theme, Wallpaper.Bright, 0f, Screen.Home, Over.Popup, darkStatus = true, darkNavigation = true),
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
    fun `vivid colours without the dark text hint keep light icons`() {
        val hint = WallpaperHint(
            colors = listOf(Color(0xFFF1B328), Color(0xFFE08A32), Color(0xFFF0D34E)),
            supportsDarkText = false,
        )

        listOf(0f, 0.25f, 0.36f).forEach { dim ->
            val icons = SystemBarBackdrop.overWallpaper(hint, dim, statusScrim = Color.Transparent).icons()

            assertEquals("dim $dim", SystemBarIcons(false, false), icons)
        }
    }

    @Test
    fun `a small dark motif does not turn icons light on a hinted wallpaper`() {
        val hint = WallpaperHint(listOf(Color(0xFF1B5E20)), supportsDarkText = true)

        val icons = SystemBarBackdrop.overWallpaper(hint, dim = 0.25f, statusScrim = LIGHT_SCRIM).icons()

        assertEquals(SystemBarIcons(true, true), icons)
    }

    @Test
    fun `no reported colour turns icons dark without the hint, until a light sheet covers the bar`() {
        val hint = WallpaperHint(listOf(Color.White), supportsDarkText = false)

        val bare = SystemBarBackdrop.overWallpaper(hint, dim = 0f, statusScrim = Color.Transparent)
        val underSheet = bare.under(SystemBarOverlay(statusBar = POPUP_SCRIM, navigationBar = Theme.Light.sheet))

        assertEquals(SystemBarIcons(false, false), bare.icons())
        assertEquals(SystemBarIcons(darkStatusBarIcons = false, darkNavigationBarIcons = true), underSheet.icons())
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

        val POPUP_SCRIM = Color.Black.copy(alpha = 0.32f)
    }
}
