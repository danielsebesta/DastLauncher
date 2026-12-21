package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val PERSONAL = 0L
private const val WORK = 10L

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconPipelineTest {
    private val platform = FakeIconPlatform()
    private val pipeline = IconPipeline(platform)
    private val personal = AppEntryId("com.example.mail", "com.example.mail.Main", PERSONAL)
    private val work = personal.copy(profileSerial = WORK)

    private fun request(id: AppEntryId, style: IconStyle = IconStyle.Colour) =
        IconRequest(id, IconMask.None, style, sizePx = 24)

    @Test
    fun `the same app in two profiles is loaded for each profile and gets its own picture`() {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        platform.icons[work] = { ColorDrawable(Color.BLUE) }

        val personalIcon = checkNotNull(pipeline.render(request(personal)))
        val workIcon = checkNotNull(pipeline.render(request(work)))

        assertEquals(listOf(personal, work), platform.loads)
        assertEquals(Color.RED, personalIcon.bitmap.centrePixel())
        assertEquals(Color.BLUE, workIcon.bitmap.centrePixel())
    }

    @Test
    fun `an app that is not in the profile has no icon`() {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        assertNull(pipeline.render(request(work)))
        assertNull(pipeline.kindOf(work, IconStyle.Colour))
    }

    @Test
    fun `the kind is remembered, so asking for it again does not read the system`() {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(personal, IconStyle.Colour))
        assertEquals(AppIconKind.Legacy, pipeline.kindOf(personal, IconStyle.Colour))
        assertEquals(1, platform.loads.size)
    }

    @Test
    fun `rendering teaches the kind`() {
        platform.icons[personal] = { ColorDrawable(Color.RED) }
        pipeline.render(request(personal))
        pipeline.kindOf(personal, IconStyle.Colour)
        assertEquals(1, platform.loads.size)
    }

    @Test
    fun `forgetting a package drops its kinds in every profile and keeps other packages`() {
        val other = AppEntryId("com.example.maps", "com.example.maps.Main", PERSONAL)
        listOf(personal, work, other).forEach { platform.icons[it] = { ColorDrawable(Color.RED) } }
        listOf(personal, work, other).forEach { pipeline.kindOf(it, IconStyle.Colour) }
        platform.loads.clear()

        pipeline.forgetPackage("com.example.mail")
        listOf(personal, work, other).forEach { pipeline.kindOf(it, IconStyle.Colour) }

        assertEquals(listOf(personal, work), platform.loads)
    }

    @Test
    fun `forgetting a profile drops only that profile`() {
        listOf(personal, work).forEach { platform.icons[it] = { ColorDrawable(Color.RED) } }
        listOf(personal, work).forEach { pipeline.kindOf(it, IconStyle.Colour) }
        platform.loads.clear()

        pipeline.forgetProfile(WORK)
        listOf(personal, work).forEach { pipeline.kindOf(it, IconStyle.Colour) }

        assertEquals(listOf(work), platform.loads)
    }

    @Test
    fun `the work badge is the system badge alone, cut out of its square`() {
        platform.badgedProfiles += WORK
        val badge = checkNotNull(pipeline.profileBadge(WORK))
        assertEquals(24, badge.width)
        assertEquals(24, badge.height)
        assertEquals(Color.RED, badge.getPixel(12, 12))
    }

    @Test
    fun `the personal profile and an unknown one have no badge`() {
        assertNull(pipeline.profileBadge(PERSONAL))
        assertNull(pipeline.profileBadge(99))
    }

    @Test
    fun `a badge is read once and forgotten with its profile`() {
        platform.badgedProfiles += WORK
        val first = pipeline.profileBadge(WORK)
        assertEquals(first, pipeline.profileBadge(WORK))
        platform.badgedProfiles -= WORK
        pipeline.forgetProfile(WORK)
        assertNull(pipeline.profileBadge(WORK))
        assertNotNull(first)
    }
}

private fun Bitmap.centrePixel(): Int = getPixel(width / 2, height / 2)
