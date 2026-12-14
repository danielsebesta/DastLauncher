package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 24

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconSilhouetteTest {
    private val platform = FakeIconPlatform()
    private val entry = AppEntryId("com.example.mail", "com.example.mail.Main", 0L)

    private fun request(style: IconStyle, mask: IconMask = IconMask.None) = IconRequest(
        entry,
        mask,
        style,
        sizePx = SIZE,
    )

    /**
     * A 24x24 legacy picture: an opaque green band on the left, transparency on the right, and three probe pixels
     * across the alpha threshold, one of them opaque white so luminance alone never decides the silhouette.
     */
    private fun legacy() = BitmapDrawable(
        null,
        Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until 6) {
                for (y in 0 until SIZE) {
                    setPixel(x, y, Color.GREEN)
                }
            }
            setPixel(6, 2, Color.argb(127, 0, 255, 0))
            setPixel(7, 2, Color.argb(128, 0, 255, 0))
            setPixel(8, 2, Color.WHITE)
        },
    )

    @Test
    fun `a themed request for a legacy icon without a monochrome layer renders a silhouette, not its colours`() {
        platform.icons[entry] = { legacy() }
        val pipeline = IconPipeline(platform)

        val silhouette = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        assertEquals(AppIconKind.Monochrome, silhouette.kind)
        assertEquals("opaque source is ink", Color.BLACK, silhouette.bitmap.getPixel(2, 12))
        assertEquals("transparent source stays transparent", 0, Color.alpha(silhouette.bitmap.getPixel(18, 12)))
        assertEquals("alpha below the threshold is dropped", 0, Color.alpha(silhouette.bitmap.getPixel(6, 2)))
        assertEquals("alpha at the threshold is ink", Color.BLACK, silhouette.bitmap.getPixel(7, 2))
        assertEquals(
            "an opaque white pixel is ink whatever its luminance",
            Color.BLACK,
            silhouette.bitmap.getPixel(8, 2),
        )
        assertEquals(AppIconKind.Monochrome, IconPipeline(platform).kindOf(entry, IconStyle.Monochrome))
    }

    /** A transparent square with an opaque red block in the middle: a glyph that fills a ninth of the layer. */
    private fun centredBlock() = BitmapDrawable(
        null,
        Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888).apply {
            for (x in SIZE / 3 until SIZE * 2 / 3) {
                for (y in SIZE / 3 until SIZE * 2 / 3) {
                    setPixel(x, y, Color.RED)
                }
            }
        },
    )

    @Test
    fun `a foreground that is a solid plate keeps the colour icon instead of an inked blob`() {
        platform.icons[entry] = {
            AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED))
        }
        val pipeline = IconPipeline(platform)

        val rendered = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        assertEquals(AppIconKind.Adaptive, rendered.kind)
        assertEquals(Color.RED, rendered.bitmap.getPixel(SIZE / 2, SIZE / 2))
        assertEquals(AppIconKind.Adaptive, pipeline.kindOf(entry, IconStyle.Monochrome))
    }

    @Test
    fun `a colour request for the same icon is unchanged`() {
        platform.icons[entry] = { legacy() }
        val pipeline = IconPipeline(platform)

        val colour = checkNotNull(pipeline.render(request(IconStyle.Colour)))

        assertEquals(AppIconKind.Legacy, colour.kind)
        assertEquals(Color.GREEN, colour.bitmap.getPixel(2, 12))
        assertEquals(Color.WHITE, colour.bitmap.getPixel(8, 2))
        assertEquals(0, Color.alpha(colour.bitmap.getPixel(18, 12)))
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(entry, IconStyle.Colour))
    }

    @Test
    fun `a themed adaptive icon without a monochrome layer silhouettes its foreground and keeps the device mask`() {
        platform.icons[entry] = {
            AdaptiveIconDrawable(ColorDrawable(Color.BLUE), centredBlock())
        }
        val pipeline = IconPipeline(platform)

        val unmasked = checkNotNull(pipeline.render(request(IconStyle.Monochrome, IconMask.None)))
        assertEquals(AppIconKind.Monochrome, unmasked.kind)
        assertEquals("the red foreground, silhouetted", Color.BLACK, unmasked.bitmap.getPixel(SIZE / 2, SIZE / 2))

        val masked = checkNotNull(pipeline.render(request(IconStyle.Monochrome, IconMask.System)))
        assertEquals(AppIconKind.Monochrome, masked.kind)
        assertEquals("the system mask still cuts the corners", 0, Color.alpha(masked.bitmap.getPixel(0, 0)))
        assertEquals(Color.BLACK, masked.bitmap.getPixel(SIZE / 2, SIZE / 2))
    }

    @Test
    fun `an app with a monochrome layer still renders that glyph, not a silhouette`() {
        platform.icons[entry] = {
            AdaptiveIconDrawable(
                ColorDrawable(Color.BLUE),
                ColorDrawable(Color.RED),
                ColorDrawable(Color.MAGENTA),
            )
        }
        val pipeline = IconPipeline(platform)

        val glyph = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        assertEquals(AppIconKind.Monochrome, glyph.kind)
        assertEquals("the glyph's own colour survives", Color.MAGENTA, glyph.bitmap.getPixel(SIZE / 2, SIZE / 2))
        assertEquals(AppIconKind.Monochrome, pipeline.kindOf(entry, IconStyle.Monochrome))
    }

    @Test
    fun `pack art still beats the silhouette in themed mode`() {
        val packPlatform = FakeIconPackPlatform()
        val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined)
        val pipeline = IconPipeline(platform, packSource)
        packPlatform.packs += InstalledIconPack("pack.high", versionCode = 1, lastUpdateTime = 1, themed = false)
        packPlatform.appFilters["pack.high"] = """
            <resources>
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="high_icon" />
            </resources>
        """
        packPlatform.drawables["pack.high" to "high_icon"] = { ColorDrawable(Color.GREEN) }
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        packSource.setActivePacks(listOf("pack.high"))
        packSource.refreshNow()

        val rendered = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        assertEquals(AppIconKind.PackArt, rendered.kind)
        assertEquals(Color.GREEN, rendered.bitmap.getPixel(0, 0))
        assertEquals(AppIconKind.PackArt, pipeline.kindOf(entry, IconStyle.Monochrome))
    }
}
