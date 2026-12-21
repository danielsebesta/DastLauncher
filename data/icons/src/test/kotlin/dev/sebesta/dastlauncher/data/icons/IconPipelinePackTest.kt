package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconPipelinePackTest {
    private val platform = FakeIconPlatform()
    private val packPlatform = FakeIconPackPlatform()
    private val packSource = IconPackSource(packPlatform, Dispatchers.Unconfined)
    private val pipeline = IconPipeline(platform, packSource)
    private val entry = AppEntryId("com.example.mail", "com.example.mail.Main", 0)

    private fun request(style: IconStyle = IconStyle.Colour) = IconRequest(entry, IconMask.None, style, sizePx = 24)

    private fun pack(
        packageName: String,
        drawable: String,
        themed: Boolean = false,
        extraXml: String = "",
        color: Int = Color.GREEN,
    ) {
        packPlatform.packs += InstalledIconPack(packageName, versionCode = 1, lastUpdateTime = 1, themed = themed)
        packPlatform.appFilters[packageName] = """
            <resources>
              <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="$drawable" />
              $extraXml
            </resources>
        """
        packPlatform.drawables[packageName to drawable] = { ColorDrawable(color) }
    }

    private fun usePacks(vararg ordered: String) {
        packSource.setActivePacks(ordered.toList())
        packSource.refreshNow()
    }

    @Test
    fun `the first pack in use wins, the platform icon is not read`() {
        pack("pack.high", "high_icon", color = Color.GREEN)
        pack("pack.low", "low_icon", color = Color.BLUE)
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high", "pack.low")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.GREEN, rendered.bitmap.getPixel(0, 0))
        assertEquals(AppIconKind.PackArt, rendered.kind)
        assertEquals(AppIconKind.PackArt, pipeline.kindOf(entry, IconStyle.Colour))
        assertEquals(emptyList<AppEntryId>(), platform.loads)
    }

    @Test
    fun `a pack drawable that cannot be loaded falls through to the next pack, then the platform`() {
        pack("pack.high", "high_icon", color = Color.GREEN)
        pack("pack.low", "low_icon", color = Color.BLUE)
        packPlatform.drawables.remove("pack.high" to "high_icon")
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high", "pack.low")

        assertEquals(Color.BLUE, checkNotNull(pipeline.render(request())).bitmap.centrePixel())

        packPlatform.drawables.remove("pack.low" to "low_icon")
        pipeline.forgetAllKinds()
        val rendered = checkNotNull(pipeline.render(request()))
        assertEquals(Color.RED, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, rendered.kind)
    }

    @Test
    fun `a pack removed while its drawable is loaded falls through to the platform icon`() {
        pack("pack.high", "high_icon")
        packPlatform.drawableFailures["pack.high" to "high_icon"] = SecurityException("pack removed")
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.RED, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, rendered.kind)
    }

    @Test
    fun `an out of memory error from a pack drawable falls through to the platform icon`() {
        pack("pack.high", "high_icon")
        packPlatform.drawables["pack.high" to "high_icon"] = { FailingDrawable(OutOfMemoryError("simulated decode")) }
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.RED, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, rendered.kind)
    }

    @Test
    fun `a non fatal draw failure from a pack falls through to the platform icon`() {
        pack("pack.high", "high_icon")
        packPlatform.drawables["pack.high" to "high_icon"] = { FailingDrawable(IllegalStateException("bad vector")) }
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.RED, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, rendered.kind)
    }

    @Test
    fun `an app no pack covers keeps its platform icon`() {
        pack("pack.high", "high_icon")
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val other = entry.copy(packageName = "com.example.maps", activityName = "com.example.maps.Main")
        platform.icons[other] = { ColorDrawable(Color.YELLOW) }

        val rendered = checkNotNull(pipeline.render(IconRequest(other, IconMask.None, IconStyle.Colour, sizePx = 24)))
        assertEquals(Color.YELLOW, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(other, IconStyle.Colour))
    }

    @Test
    fun `a themed pack is skipped while themed icons are off and tinted as a glyph while on`() {
        pack("pack.themed", "glyph_icon", themed = true, color = Color.MAGENTA)
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.themed")

        assertEquals(Color.RED, checkNotNull(pipeline.render(request(IconStyle.Colour))).bitmap.centrePixel())

        val glyph = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))
        assertEquals(Color.MAGENTA, glyph.bitmap.getPixel(glyph.bitmap.width / 2, glyph.bitmap.height / 2))
        assertEquals(Color.TRANSPARENT, glyph.bitmap.getPixel(0, 0))
        assertEquals(AppIconKind.Monochrome, glyph.kind)
        assertEquals(AppIconKind.Monochrome, pipeline.kindOf(entry, IconStyle.Monochrome))
    }

    @Test
    fun `legacy iconback and iconmask layers are ignored when the named drawable is missing`() {
        pack(
            packageName = "pack.high",
            drawable = "gone_icon",
            color = Color.GREEN,
            extraXml = """
              <iconback img1="ic_back" />
              <iconmask img1="ic_mask" />
              <iconupon img1="ic_upon" />
              <scale factor="0.5" />
            """,
        )
        packPlatform.drawables.remove("pack.high" to "gone_icon")
        packPlatform.drawables["pack.high" to "ic_back"] = { ColorDrawable(Color.GREEN) }
        packPlatform.drawables["pack.high" to "ic_upon"] = { ColorDrawable(Color.BLUE) }
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.RED, rendered.bitmap.centrePixel())
        assertEquals(AppIconKind.Legacy, rendered.kind)
    }

    @Test
    fun `without a pack source the platform icon is used as before`() {
        val plain = IconPipeline(platform)
        platform.icons[entry] = { ColorDrawable(Color.RED) }

        assertEquals(Color.RED, checkNotNull(plain.render(request())).bitmap.centrePixel())

        val solid = checkNotNull(plain.render(request(IconStyle.Monochrome)))
        assertEquals(AppIconKind.Legacy, solid.kind)
        assertEquals(Color.RED, solid.bitmap.centrePixel())
    }

    private class FailingDrawable(private val failure: Throwable) : Drawable() {
        override fun draw(canvas: Canvas): Unit = throw failure

        override fun setAlpha(alpha: Int) = Unit

        override fun setColorFilter(colorFilter: android.graphics.ColorFilter?) = Unit

        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }
}

private fun Bitmap.centrePixel(): Int = getPixel(width / 2, height / 2)
