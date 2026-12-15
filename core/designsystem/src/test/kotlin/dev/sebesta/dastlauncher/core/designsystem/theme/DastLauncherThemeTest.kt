package dev.sebesta.dastlauncher.core.designsystem.theme

import android.app.Application
import android.graphics.drawable.ColorDrawable
import android.os.PowerManager
import androidx.activity.ComponentActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ROOT = "root"

/** The theme sits at the root of every screen, including home, so it must add nothing the wallpaper could not show. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w200dp-h200dp-mdpi")
class DastLauncherThemeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    /** The test activity has an opaque window background of its own; a launcher window has none. */
    @Before
    fun makeTheWindowTransparent() {
        compose.runOnUiThread { compose.activity.window.setBackgroundDrawable(ColorDrawable(0)) }
    }

    private lateinit var scheme: ColorScheme
    private lateinit var dynamic: ColorScheme
    private lateinit var tones: ContainerTones
    private var reducedEffects: Boolean? = null

    private fun show(darkTheme: Boolean?) {
        compose.setContent {
            val context = LocalContext.current
            val dark = darkTheme ?: isSystemInDarkTheme()
            DastLauncherTheme(darkTheme = dark) {
                scheme = MaterialTheme.colorScheme
                dynamic = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                tones = platformContainerTones(context)
                Box(Modifier.fillMaxSize().testTag(ROOT))
            }
        }
    }

    @Test
    fun `the theme paints no background, so the wallpaper shows through an empty home`() {
        show(darkTheme = true)

        val pixels = compose.onNodeWithTag(ROOT).captureToImage().toPixelMap()

        val opaque = (0 until pixels.height).flatMap { y -> (0 until pixels.width).map { x -> pixels[x, y] } }
            .count { it.alpha > 0f }
        assertEquals(0, opaque)
    }

    @Test
    fun `the light theme paints no background either`() {
        show(darkTheme = false)

        val pixels = compose.onNodeWithTag(ROOT).captureToImage().toPixelMap()

        assertEquals(Color.Transparent, pixels[0, 0])
        assertEquals(Color.Transparent, pixels[pixels.width / 2, pixels.height / 2])
    }

    @Test
    @Config(qualifiers = "night")
    fun `in the dark system theme the whole app uses the dynamic dark scheme with tonal containers`() {
        show(darkTheme = null)
        compose.waitForIdle()

        assertEquals(dynamic.primary, scheme.primary)
        assertEquals(dynamic.surfaceContainer, scheme.surfaceContainer)
        assertEquals(tones.primary30, scheme.primaryContainer)
        assertEquals(tones.primary90, scheme.onPrimaryContainer)
        assertEquals(tones.secondary30, scheme.secondaryContainer)
        assertEquals(tones.secondary90, scheme.onSecondaryContainer)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `in the light system theme the whole app uses the dynamic light scheme with tonal containers`() {
        show(darkTheme = null)
        compose.waitForIdle()

        assertEquals(dynamic.primary, scheme.primary)
        assertEquals(tones.secondary90, scheme.secondaryContainer)
        assertEquals(tones.secondary30, scheme.onSecondaryContainer)
    }

    private fun showMode(mode: ThemeMode) {
        compose.setContent {
            DastLauncherTheme(themeMode = mode) {
                scheme = MaterialTheme.colorScheme
                dynamic = dynamicDarkColorScheme(LocalContext.current)
                reducedEffects = DastTheme.reducedEffects
                Box(Modifier.fillMaxSize().testTag(ROOT))
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `pure black paints the backgrounds black and keeps the dynamic tint on controls`() {
        showMode(ThemeMode.PureBlack)

        listOf(scheme.background, scheme.surface, scheme.surfaceContainerLow).forEach { assertEquals(Color.Black, it) }
        assertEquals(dynamic.primary, scheme.primary)
        assertEquals(dynamic.surfaceContainerHigh, scheme.surfaceContainerHigh)
        assertNotEquals(Color.Black, scheme.surfaceContainerHigh)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `an explicit dark choice is dark and not black while the system is light`() {
        showMode(ThemeMode.Dark)

        assertEquals(dynamic.surface, scheme.surface)
        assertNotEquals(Color.Black, scheme.surface)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `battery saver turns follow system dark and reduces effects`() {
        shadowOf(compose.activity.getSystemService(PowerManager::class.java)).setIsPowerSaveMode(true)

        showMode(ThemeMode.System)

        assertEquals(dynamic.surface, scheme.surface)
        assertEquals(true, reducedEffects)
    }

    @Test
    @Config(qualifiers = "notnight")
    fun `without battery saver effects run in full`() {
        showMode(ThemeMode.System)

        assertEquals(false, reducedEffects)
    }

    @Test
    fun `dark and light themes use different dynamic colours`() {
        show(darkTheme = true)
        compose.waitForIdle()
        val dark = scheme.primaryContainer
        val application = ApplicationProvider.getApplicationContext<Application>()

        assertNotEquals(dark, dynamicLightColorScheme(application).primaryContainer)
    }
}
