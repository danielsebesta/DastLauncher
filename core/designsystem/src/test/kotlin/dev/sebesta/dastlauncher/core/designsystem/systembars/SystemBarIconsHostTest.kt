package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SystemBarIconsHostTest {
    private val darkBackdrop = SystemBarBackdrop.overSurface(Color(0xFF0A0A10))
    private val lightBackdrop = SystemBarBackdrop.overSurface(Color(0xFFFBF8FF))
    private val light = SystemBarIcons(darkStatusBarIcons = false, darkNavigationBarIcons = false)
    private val dark = SystemBarIcons(darkStatusBarIcons = true, darkNavigationBarIcons = true)

    @Test
    fun `an overlay wins over home even when home asks again later`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, darkBackdrop)
        val search = SystemBarIconsHost.Request(SystemBarLayer.Overlay, lightBackdrop)

        host.add(search)
        host.add(home)
        home.backdrop = darkBackdrop

        assertEquals(dark, host.current)
    }

    @Test
    fun `closing the overlay gives the bars back to the screen under it, then to the theme`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, darkBackdrop)
        val search = SystemBarIconsHost.Request(SystemBarLayer.Overlay, lightBackdrop)
        host.add(home)
        host.add(search)

        host.remove(search)
        assertEquals(light, host.current)

        host.remove(home)
        assertNull(host.current)
    }

    @Test
    fun `a request that changes its backdrop changes the current icons`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, darkBackdrop)
        host.add(home)

        home.backdrop = lightBackdrop

        assertEquals(dark, host.current)
    }

    @Test
    fun `a popup's scrim counts over the screen it belongs to and goes with the popup`() {
        val host = SystemBarIconsHost()
        host.add(SystemBarIconsHost.Request(SystemBarLayer.Screen, SystemBarBackdrop.overSurface(Color(0xFFA0A0A0))))
        assertEquals(dark, host.current)

        val popup = SystemBarIconsHost.Overlay(SystemBarLayer.Screen, SystemBarOverlay.scrim(STRONG_SCRIM))
        host.add(popup)
        assertEquals(light, host.current)
        assertEquals(dark, host.composited(skip = popup)?.icons())

        host.remove(popup)
        assertEquals(dark, host.current)
    }

    @Test
    fun `a popup's scrim on home does not reach the search surface over it`() {
        val host = SystemBarIconsHost()
        host.add(SystemBarIconsHost.Request(SystemBarLayer.Screen, darkBackdrop))
        host.add(SystemBarIconsHost.Overlay(SystemBarLayer.Screen, SystemBarOverlay.scrim(STRONG_SCRIM)))
        host.add(SystemBarIconsHost.Request(SystemBarLayer.Overlay, lightBackdrop))

        assertEquals(dark, host.current)
    }

    private companion object {
        val STRONG_SCRIM = Color.Black.copy(alpha = 0.6f)
    }
}
