package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.Bitmap
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode
import kotlin.math.max
import kotlin.math.min

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CoverToneTest {
    private val darkBlue = Color(0xFF394856)
    private val covers = listOf(
        Color.White,
        Color.Black,
        Color.Gray,
        Color.Red,
        Color.Green,
        Color.Blue,
        Color.Yellow,
        Color.Cyan,
        Color.Magenta,
        Color(0xFFF28C1E),
    )

    @Test
    fun `text on the card stays legible with any cover`() {
        listOf(darkColorScheme(), lightColorScheme()).forEach { scheme ->
            covers.forEach { cover ->
                val fill = CoverTone.toned(cover, scheme.secondaryContainer)
                val ratio = contrast(scheme.onSecondaryContainer, fill)

                assertTrue("$cover on ${scheme.secondaryContainer}: $ratio", ratio >= 4.5f)
            }
        }
    }

    @Test
    fun `an orange cover on a blue card stays warm instead of turning gray`() {
        val fill = CoverTone.toned(Color(0xFFF28C1E), darkBlue)

        assertTrue("$fill", fill.red > fill.green && fill.green > fill.blue)
        assertTrue("$fill", fill.red - fill.blue > 0.15f)
    }

    @Test
    fun `a cover without color leaves the color of the card`() {
        listOf(Color.White, Color.Black, Color.Gray).forEach { cover ->
            val fill = CoverTone.toned(cover, darkBlue)

            assertEquals(darkBlue.red, fill.red, 0.01f)
            assertEquals(darkBlue.green, fill.green, 0.01f)
            assertEquals(darkBlue.blue, fill.blue, 0.01f)
        }
    }

    @Test
    fun `only a few pixels of the cover are left so no shape shows behind the text`() {
        val cover = Bitmap.createBitmap(320, 160, Bitmap.Config.ARGB_8888).asImageBitmap()

        val tone = CoverTone.of(cover, darkBlue)

        assertTrue(tone.width <= CoverTone.LONGEST_SIDE_PX)
        assertTrue(tone.height < tone.width)
    }

    private fun contrast(first: Color, second: Color): Float {
        val lighter = max(first.luminance(), second.luminance())
        val darker = min(first.luminance(), second.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
