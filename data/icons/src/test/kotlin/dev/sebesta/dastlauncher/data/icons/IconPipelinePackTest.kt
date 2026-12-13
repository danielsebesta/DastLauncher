package dev.sebesta.dastlauncher.data.icons

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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

        assertEquals(Color.BLUE, checkNotNull(pipeline.render(request())).bitmap.getPixel(0, 0))

        packPlatform.drawables.remove("pack.low" to "low_icon")
        pipeline.forgetAllKinds()
        val rendered = checkNotNull(pipeline.render(request()))
        assertEquals(Color.RED, rendered.bitmap.getPixel(0, 0))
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
        assertEquals(Color.YELLOW, rendered.bitmap.getPixel(0, 0))
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(other, IconStyle.Colour))
    }

    @Test
    fun `a themed pack is skipped while themed icons are off and tinted as a glyph while on`() {
        pack("pack.themed", "glyph_icon", themed = true, color = Color.MAGENTA)
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.themed")

        assertEquals(Color.RED, checkNotNull(pipeline.render(request(IconStyle.Colour))).bitmap.getPixel(0, 0))

        val glyph = checkNotNull(pipeline.render(request(IconStyle.Monochrome)))
        assertEquals(Color.MAGENTA, glyph.bitmap.getPixel(0, 0))
        assertEquals(AppIconKind.Monochrome, glyph.kind)
        assertEquals(AppIconKind.Monochrome, pipeline.kindOf(entry, IconStyle.Monochrome))
    }

    @Test
    fun `when the named drawable is gone the back and upon layers are composed instead`() {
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
        packPlatform.drawables["pack.high" to "ic_mask"] = { ColorDrawable(Color.WHITE) }
        packPlatform.drawables["pack.high" to "ic_upon"] = { ColorDrawable(Color.BLUE) }
        platform.icons[entry] = { ColorDrawable(Color.RED) }
        usePacks("pack.high")

        val rendered = checkNotNull(pipeline.render(request()))

        assertEquals(Color.BLUE, rendered.bitmap.getPixel(12, 12))
        assertEquals(Color.GREEN, rendered.bitmap.getPixel(0, 0))
    }

    @Test
    fun `without a pack source the platform icon is used as before`() {
        val plain = IconPipeline(platform)
        platform.icons[entry] = { ColorDrawable(Color.RED) }

        assertEquals(Color.RED, checkNotNull(plain.render(request())).bitmap.getPixel(0, 0))

        // Themed with neither a pack nor a monochrome layer: a silhouette keeps the icon themed, in ink, not red.
        val silhouette = checkNotNull(plain.render(request(IconStyle.Monochrome)))
        assertEquals(AppIconKind.Monochrome, silhouette.kind)
        assertEquals(Color.BLACK, silhouette.bitmap.getPixel(0, 0))
    }
}
