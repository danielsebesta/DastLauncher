package dev.sebesta.dastlauncher.core.designsystem.systembars

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** One owner decides the bar icons: an overlay wins over the screen under it, whichever asked last. */
class SystemBarIconsHostTest {
    private val light = SystemBarIcons(darkStatusBarIcons = false, darkNavigationBarIcons = false)
    private val dark = SystemBarIcons(darkStatusBarIcons = true, darkNavigationBarIcons = true)

    @Test
    fun `an overlay wins over home even when home asks again later`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, light)
        val search = SystemBarIconsHost.Request(SystemBarLayer.Overlay, dark)

        host.add(search)
        host.add(home)
        home.icons = light

        assertEquals(dark, host.current)
    }

    @Test
    fun `closing the overlay gives the bars back to the screen under it, then to the theme`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, light)
        val search = SystemBarIconsHost.Request(SystemBarLayer.Overlay, dark)
        host.add(home)
        host.add(search)

        host.remove(search)
        assertEquals(light, host.current)

        host.remove(home)
        assertNull(host.current)
    }

    @Test
    fun `a request that changes its icons changes the current ones`() {
        val host = SystemBarIconsHost()
        val home = SystemBarIconsHost.Request(SystemBarLayer.Screen, light)
        host.add(home)

        home.icons = dark

        assertEquals(dark, host.current)
    }
}
