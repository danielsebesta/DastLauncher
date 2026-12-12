package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import coil3.Extras
import coil3.request.Options
import coil3.size.Size
import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppEntryIdKeyerTest {
    private val keyer = AppEntryIdKeyer(defaultSizePx = 96)
    private val id = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)

    private fun options(
        size: Int? = 120,
        mask: IconMask = IconMask.None,
        style: IconStyle = IconStyle.Colour,
    ) = Options(
        context = ApplicationProvider.getApplicationContext<Application>(),
        size = size?.let { Size(it, it) } ?: Size.ORIGINAL,
        extras = Extras.Builder().apply {
            set(maskKey, mask)
            set(styleKey, style)
        }.build(),
    )

    @Test
    fun `the same request gives the same key`() {
        assertEquals(keyer.key(id, options()), keyer.key(id.copy(), options()))
    }

    @Test
    fun `the same app in another profile gets another key`() {
        assertNotEquals(keyer.key(id, options()), keyer.key(id.copy(profileSerial = 10), options()))
    }

    @Test
    fun `another activity of the same package gets another key`() {
        assertNotEquals(
            keyer.key(id, options()),
            keyer.key(id.copy(activityName = "com.example.mail.Compose"), options()),
        )
    }

    @Test
    fun `mask, style and size each change the key`() {
        val keys = setOf(
            keyer.key(id, options()),
            keyer.key(id, options(mask = IconMask.System)),
            keyer.key(id, options(style = IconStyle.Monochrome)),
            keyer.key(id, options(size = 64)),
        )
        assertEquals(4, keys.size)
    }

    @Test
    fun `a request with no size is keyed at the launcher icon size`() {
        assertEquals(keyer.key(id, options(size = null)), keyer.key(id, options(size = 96)))
    }

    @Test
    fun `an oversized request is keyed at the cap`() {
        assertEquals(keyer.key(id, options(size = IconRequest.MAX_SIZE_PX)), keyer.key(id, options(size = 4000)))
    }

    @Test
    fun `the key can be found by profile or by package`() {
        val key = checkNotNull(keyer.key(id, options()))
        assertTrue(key.isKeyOfProfile(0))
        assertTrue(!key.isKeyOfProfile(1) && !key.isKeyOfProfile(10))
        assertTrue(key.isKeyOfPackage("com.example.mail"))
        assertTrue(!key.isKeyOfPackage("com.example"))
    }
}
