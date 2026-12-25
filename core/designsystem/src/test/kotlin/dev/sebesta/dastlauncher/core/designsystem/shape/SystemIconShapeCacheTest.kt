package dev.sebesta.dastlauncher.core.designsystem.shape

import android.content.res.Configuration
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SystemIconShapeCacheTest {
    private var reads = 0
    private val cache = SystemIconShapeCache { RoundedCornerShape((++reads).dp) }

    private fun configuration(uiMode: Int = Configuration.UI_MODE_NIGHT_NO) =
        Configuration().apply { this.uiMode = uiMode }

    @Test
    fun `every icon of one configuration shares one mask read`() {
        val first = cache.shapeFor(configuration())

        repeat(ICONS) { assertSame(first, cache.shapeFor(configuration())) }

        assertEquals(1, reads)
    }

    @Test
    fun `a new configuration reads the mask again`() {
        val day = cache.shapeFor(configuration())

        val night = cache.shapeFor(configuration(Configuration.UI_MODE_NIGHT_YES))

        assertNotSame(day, night)
        assertEquals(2, reads)
    }

    @Test
    fun `changing the configuration it was given afterwards does not change the key`() {
        val given = configuration()
        val first = cache.shapeFor(given)
        given.uiMode = Configuration.UI_MODE_NIGHT_YES

        assertSame(first, cache.shapeFor(configuration()))
    }

    private companion object {
        const val ICONS = 40
    }
}
