package dev.sebesta.dastlauncher.core.designsystem.motion

import android.app.Application
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private val animationScales = listOf(
    Settings.Global.ANIMATOR_DURATION_SCALE,
    Settings.Global.WINDOW_ANIMATION_SCALE,
    Settings.Global.TRANSITION_ANIMATION_SCALE,
)

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReducedMotionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val resolver = ApplicationProvider.getApplicationContext<Application>().contentResolver
    private var reduced: Boolean? = null

    @Before
    fun enableAllAnimations() {
        setAllScales(ANIMATIONS_ON)
    }

    private fun setScale(name: String, value: Float) {
        Settings.Global.putFloat(resolver, name, value)
    }

    private fun setAllScales(value: Float) {
        animationScales.forEach { setScale(it, value) }
    }

    private fun show() {
        compose.setContent {
            reduced = rememberReducedMotion()
            Box(Modifier)
        }
        compose.waitForIdle()
    }

    @Test
    fun `animationsReduced is true when any one scale is below full speed`() {
        animationScales.forEach { zeroScale ->
            setAllScales(ANIMATIONS_ON)
            assertFalse("all on, before zeroing $zeroScale", resolver.animationsReduced())

            setScale(zeroScale, ANIMATIONS_OFF)
            assertTrue("only $zeroScale zero", resolver.animationsReduced())

            setScale(zeroScale, ANIMATIONS_ON)
            assertFalse("only $zeroScale restored", resolver.animationsReduced())
        }
    }

    @Test
    fun `a fractional scale counts as reduced motion`() {
        setScale(Settings.Global.ANIMATOR_DURATION_SCALE, 0.5f)

        assertTrue(resolver.animationsReduced())
    }

    @Test
    fun `rememberReducedMotion follows any scale changed while composed`() {
        show()
        assertEquals(false, reduced)

        animationScales.forEach { zeroScale ->
            setScale(zeroScale, ANIMATIONS_OFF)
            compose.waitForIdle()
            assertEquals("only $zeroScale zero", true, reduced)

            setScale(zeroScale, ANIMATIONS_ON)
            compose.waitForIdle()
            assertEquals("only $zeroScale restored", false, reduced)
        }
    }

    @Test
    fun `rememberReducedMotion starts reduced when a scale is already zero`() {
        setScale(Settings.Global.WINDOW_ANIMATION_SCALE, ANIMATIONS_OFF)

        show()

        assertEquals(true, reduced)
    }
}

private const val ANIMATIONS_ON = 1f
private const val ANIMATIONS_OFF = 0f
