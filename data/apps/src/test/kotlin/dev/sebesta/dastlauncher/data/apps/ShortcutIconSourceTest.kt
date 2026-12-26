package dev.sebesta.dastlauncher.data.apps

import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import android.os.PersistableBundle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShortcutIconSourceTest {
    @Test
    fun `an adaptive shortcut icon is maskable`() {
        val adaptive = AdaptiveIconDrawable(ColorDrawable(), ColorDrawable())

        assertTrue(shortcutIconSource(adaptive, null).maskable)
    }

    @Test
    fun `chrome's adaptive webapp extra marks a bitmap shortcut icon as maskable`() {
        val extras = PersistableBundle().apply {
            putBoolean(WEBAPP_ICON_ADAPTIVE_EXTRA, true)
        }

        val source = shortcutIconSource(ColorDrawable(), extras)

        assertTrue(source.maskable)
    }

    @Test
    fun `a non adaptive webapp shortcut icon stays a legacy icon`() {
        val extras = PersistableBundle().apply {
            putBoolean(WEBAPP_ICON_ADAPTIVE_EXTRA, false)
        }

        assertFalse(shortcutIconSource(ColorDrawable(), extras).maskable)
        assertFalse(shortcutIconSource(ColorDrawable(), null).maskable)
    }
}
