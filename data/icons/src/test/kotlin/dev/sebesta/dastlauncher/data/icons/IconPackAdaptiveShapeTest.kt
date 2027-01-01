package dev.sebesta.dastlauncher.data.icons

import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconPackAdaptiveShapeTest {
    private val packPlatform = FakeIconPackPlatform()
    private val platform = FakeIconPlatform()
    private val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined, unwritableFilterCache())
    private val pipeline = IconPipeline(platform, packSource)
    private val entry = AppEntryId("com.example.mail", "com.example.mail.Main", 0)

    @Test
    fun `adaptive pack art is corner cut when the shape is not system`() {
        val adaptive = AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED))
        packPlatform.packs += InstalledIconPack("pack.adaptive", 1, 1, themed = false)
        packPlatform.appFilters["pack.adaptive"] = """
            <resources>
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="adaptive" />
            </resources>
        """
        packPlatform.drawables["pack.adaptive" to "adaptive"] = { adaptive }
        packSource.setActivePacks(listOf("pack.adaptive"))
        packSource.refreshNow()

        val unshaped = checkNotNull(
            pipeline.render(
                IconRequest(
                    entry,
                    IconMask.None,
                    IconStyle.Colour,
                    sizePx = 48,
                    appIconShape = AppIconShape.System,
                ),
            ),
        )
        val circle = checkNotNull(
            pipeline.render(
                IconRequest(
                    entry,
                    IconMask.None,
                    IconStyle.Colour,
                    sizePx = 48,
                    appIconShape = AppIconShape.Circle,
                ),
            ),
        )
        val corner = 0 to 0
        assertNotEquals(unshaped.bitmap.getPixel(corner.first, corner.second), Color.TRANSPARENT)
        assertEquals(Color.TRANSPARENT, circle.bitmap.getPixel(corner.first, corner.second))
    }
}
