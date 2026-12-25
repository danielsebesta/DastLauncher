package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class RailShadowTest {
    private val shadow = mutableStateOf(Color.White.copy(alpha = 0.4f))
    private val paint = RailPaint(
        color = mutableStateOf(Color.Black),
        accent = mutableStateOf(Color.Blue),
        shadow = shadow,
        glyphInset = 0f,
        starSize = 0f,
        gearSize = 0f,
        glyphShadowRadius = 2f,
        glyphShadowDy = 1f,
    )

    @Test
    fun `dark letters keep the light shadow of the wallpaper`() {
        assertEquals(Color.White.copy(alpha = 0.4f), paint.glyphShadow(1f).color)
    }

    @Test
    fun `the shadow fades with its letter`() {
        assertEquals(Color.White.copy(alpha = 0.2f), paint.glyphShadow(0.5f).color)
    }

    @Test
    fun `the shadow goes away once the list lies under the letters`() {
        paint.glyphShadow(1f)
        shadow.value = Color.Transparent
        assertEquals(0f, paint.glyphShadow(1f).color.alpha)
    }
}
