package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 24
private const val LAYER_SIZE = 108
private const val DISC_RADIUS = 30f
private const val GLYPH_HALF_SIDE = 8f
private const val HALF_ALPHA = 128

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconWithoutMonochromeLayerTest {
    private val platform = FakeIconPlatform()
    private val entry = AppEntryId("com.example.mail", "com.example.mail.Main", 0L)

    private fun request(style: IconStyle, mask: IconMask = IconMask.None) = IconRequest(
        entry,
        mask,
        style,
        sizePx = SIZE,
    )

    private fun legacy() = BitmapDrawable(
        null,
        Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until 6) {
                for (y in 0 until SIZE) {
                    setPixel(x, y, Color.GREEN)
                }
            }
        },
    )

    private fun discWithGlyph() = BitmapDrawable(
        null,
        Bitmap.createBitmap(LAYER_SIZE, LAYER_SIZE, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            val centre = LAYER_SIZE / 2f
            canvas.drawCircle(centre, centre, DISC_RADIUS, Paint().apply { color = Color.BLUE })
            canvas.drawRect(
                centre - GLYPH_HALF_SIDE,
                centre - GLYPH_HALF_SIDE,
                centre + GLYPH_HALF_SIDE,
                centre + GLYPH_HALF_SIDE,
                Paint().apply { color = Color.WHITE },
            )
        },
    )

    @Test
    fun `a themed legacy icon without a monochrome layer becomes a glyph`() {
        platform.icons[entry] = { legacy() }

        assertBecomesAGlyph(IconMask.None)
    }

    @Test
    fun `a themed adaptive icon without a monochrome layer becomes a glyph`() {
        platform.icons[entry] = { AdaptiveIconDrawable(ColorDrawable(Color.GREEN), discWithGlyph()) }

        assertBecomesAGlyph(IconMask.None)
        assertBecomesAGlyph(IconMask.System)
    }

    private fun assertBecomesAGlyph(mask: IconMask) {
        val pipeline = IconPipeline(platform)

        val rendered = checkNotNull(pipeline.render(request(IconStyle.Monochrome, mask)))

        assertEquals(AppIconKind.Monochrome, rendered.kind)
        assertEquals(AppIconKind.Monochrome, pipeline.kindOf(entry, IconStyle.Monochrome))
        assertEquals("the corner is left to the plate", 0, Color.alpha(rendered.bitmap.getPixel(0, 0)))
        assertTrue(
            "something is drawn",
            (0 until SIZE).any {
                Color.alpha(rendered.bitmap.getPixel(it, SIZE / 2)) >
                    HALF_ALPHA
            },
        )
    }

    @Test
    fun `a colour request for the same icon is unchanged`() {
        platform.icons[entry] = { legacy() }
        val pipeline = IconPipeline(platform)

        val colour = checkNotNull(pipeline.render(request(IconStyle.Colour)))

        assertEquals(AppIconKind.Legacy, colour.kind)
        assertEquals(Color.GREEN, colour.bitmap.getPixel(SIZE / 2, 12))
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(entry, IconStyle.Colour))
    }

    @Test
    fun `an app with a monochrome layer still renders that glyph`() {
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
    fun `invert colors turns an app's own monochrome glyph inside out`() {
        platform.icons[entry] = {
            AdaptiveIconDrawable(ColorDrawable(Color.BLUE), ColorDrawable(Color.RED), centredMark())
        }
        val pipeline = IconPipeline(platform)
        val plain = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        pipeline.setTweaks(IconTweaks(invert = true))
        val inverted = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))

        assertEquals(AppIconKind.Monochrome, inverted.kind)
        assertTrue("the mark is drawn", Color.alpha(plain.bitmap.getPixel(SIZE / 2, SIZE / 2)) > HALF_ALPHA)
        assertTrue("the mark is cut out", Color.alpha(inverted.bitmap.getPixel(SIZE / 2, SIZE / 2)) < HALF_ALPHA)
    }

    private fun centredMark() = BitmapDrawable(
        null,
        Bitmap.createBitmap(LAYER_SIZE, LAYER_SIZE, Bitmap.Config.ARGB_8888).apply {
            val centre = LAYER_SIZE / 2f
            Canvas(this).drawRect(
                centre - GLYPH_HALF_SIDE,
                centre - GLYPH_HALF_SIDE,
                centre + GLYPH_HALF_SIDE,
                centre + GLYPH_HALF_SIDE,
                Paint().apply { color = Color.WHITE },
            )
        },
    )

    @Test
    fun `pack art still beats the platform icon in themed mode`() {
        val packPlatform = FakeIconPackPlatform()
        val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined, unwritableFilterCache())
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
