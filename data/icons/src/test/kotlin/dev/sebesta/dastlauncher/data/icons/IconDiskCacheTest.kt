package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.core.graphics.createBitmap
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.request.Options
import coil3.size.Size
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconDiskCacheTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val mail = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)
    private val privateApp = mail.copy(profileSerial = 11)

    private fun iconRequest(
        id: AppEntryId = mail,
        mask: IconMask = IconMask.None,
        style: IconStyle = IconStyle.Colour,
        sizePx: Int = 64,
        shape: AppIconShape = AppIconShape.Circle,
    ) = IconRequest(id = id, mask = mask, style = style, sizePx = sizePx, appIconShape = shape)

    private fun sampleBitmap(color: Int = Color.RED, sizePx: Int = 48): Bitmap =
        createBitmap(sizePx, sizePx).apply { eraseColor(color) }

    @Test
    fun `cache key misses when lastUpdateTime or pack revision changes`() {
        val base = IconDiskCacheKey.of(iconRequest(), packageLastUpdateTime = 100L, packRevision = "platform")
        val updatedApp = IconDiskCacheKey.of(iconRequest(), packageLastUpdateTime = 200L, packRevision = "platform")
        val packSwitched = IconDiskCacheKey.of(
            iconRequest(),
            packageLastUpdateTime = 100L,
            packRevision = "com.pack.one@1:10",
        )
        val themed = IconDiskCacheKey.of(
            iconRequest(style = IconStyle.Monochrome),
            packageLastUpdateTime = 100L,
            packRevision = "platform",
        )
        val resized = IconDiskCacheKey.of(
            iconRequest(sizePx = 96),
            packageLastUpdateTime = 100L,
            packRevision = "platform",
        )
        val masked = IconDiskCacheKey.of(
            iconRequest(mask = IconMask.System),
            packageLastUpdateTime = 100L,
            packRevision = "platform",
        )
        val reshaped = IconDiskCacheKey.of(
            iconRequest(shape = AppIconShape.Squircle),
            packageLastUpdateTime = 100L,
            packRevision = "platform",
        )

        assertNotEquals(base, updatedApp)
        assertNotEquals(base, packSwitched)
        assertNotEquals(base, themed)
        assertNotEquals(base, resized)
        assertNotEquals(base, masked)
        assertNotEquals(base, reshaped)

        val dir = tempFolder.newFolder("icons-key-miss")
        val cache = IconDiskCache(dir)
        cache.write(base, RenderedIcon(sampleBitmap(Color.BLUE), AppIconKind.Adaptive))

        assertNotNull(cache.read(base))
        assertNull(cache.read(updatedApp))
        assertNull(cache.read(packSwitched))
    }

    @Test
    fun `private profile icons are never written to or read from disk`() {
        val dir = tempFolder.newFolder("icons-private")
        val cache = IconDiskCache(dir, isPrivateProfile = { it == 11L })
        val key = IconDiskCacheKey.of(
            iconRequest(id = privateApp),
            packageLastUpdateTime = 1L,
            packRevision = "platform",
        )

        cache.write(key, RenderedIcon(sampleBitmap(Color.GREEN), AppIconKind.Legacy))

        assertNull(cache.read(key))
        assertNull(cache.readKind(key))
        assertEquals(0, dir.listFiles()?.size ?: 0)
        assertEquals(0L, cache.totalSizeBytes())
    }

    @Test
    fun `cache enforces size bound by evicting oldest lastModified entries first`() {
        val dir = tempFolder.newFolder("icons-evict")
        var now = 1_000L
        val seedCache = IconDiskCache(dir, maxBytes = 10_000_000L, clock = { now })
        val probeKey = IconDiskCacheKey.of(iconRequest(sizePx = 128), 1L, "platform")
        seedCache.write(probeKey, RenderedIcon(sampleBitmap(Color.MAGENTA, sizePx = 128), AppIconKind.Adaptive))
        val singleFileSize = seedCache.totalSizeBytes()
        seedCache.clear()
        assertTrue(singleFileSize > 0L)

        // Room for at most 2 entries: writing 3 evicts the oldest one, and reading an older one keeps it fresh.
        val boundedCache = IconDiskCache(dir, maxBytes = singleFileSize * 2L + 64L, clock = { now })
        val k1 = IconDiskCacheKey.of(
            iconRequest(id = mail.copy(packageName = "pkg.one"), sizePx = 128),
            1L,
            "platform",
        )
        val k2 = IconDiskCacheKey.of(
            iconRequest(id = mail.copy(packageName = "pkg.two"), sizePx = 128),
            1L,
            "platform",
        )
        val k3 = IconDiskCacheKey.of(
            iconRequest(id = mail.copy(packageName = "pkg.three"), sizePx = 128),
            1L,
            "platform",
        )

        now = 1_000L
        boundedCache.write(k1, RenderedIcon(sampleBitmap(Color.RED, sizePx = 128), AppIconKind.Adaptive))
        now = 2_000L
        boundedCache.write(k2, RenderedIcon(sampleBitmap(Color.GREEN, sizePx = 128), AppIconKind.Adaptive))
        // Touch k1 so k2 becomes the oldest by lastModified.
        now = 3_000L
        assertNotNull(boundedCache.read(k1))
        now = 4_000L
        boundedCache.write(k3, RenderedIcon(sampleBitmap(Color.BLUE, sizePx = 128), AppIconKind.Adaptive))

        assertTrue(boundedCache.totalSizeBytes() <= singleFileSize * 2L + 64L)
        assertNotNull(boundedCache.read(k1))
        assertNull(boundedCache.read(k2))
        assertNotNull(boundedCache.read(k3))
        assertTrue(dir.listFiles()?.none { it.name.endsWith(".tmp") } == true)
    }

    @Test
    fun `corrupt file is discarded cleanly and returns null`() {
        val dir = tempFolder.newFolder("icons-corrupt")
        val cache = IconDiskCache(dir)
        val key = IconDiskCacheKey.of(iconRequest(), 1L, "platform")
        File(dir, key.fileName).writeBytes(byteArrayOf(99, 0, 1, 2))

        assertNull(cache.read(key))
        assertFalse(File(dir, key.fileName).exists())
    }

    @Test
    fun `fetcher reads disk cache before touching platform and writes through on miss`() = runTest {
        val dir = tempFolder.newFolder("icons-fetcher")
        val guardPlatform = FakeIconPlatform(defaultSizePx = 48).apply {
            icons[mail] = { ColorDrawable(Color.CYAN) }
            icons[privateApp] = { ColorDrawable(Color.YELLOW) }
            lastUpdateTimes[mail] = 42L
        }
        val guard = PrivateProfileGuard(guardPlatform).apply { setSerial(11L) }
        val diskCache = IconDiskCache(dir, isPrivateProfile = guard::isPrivate)
        val pipeline = IconPipeline(guardPlatform, diskCache = diskCache, privateProfileGuard = guard)
        val dummyLoader = ImageLoader.Builder(context).build()
        val factory = AppIconFetcher.Factory(pipeline, defaultSizePx = 48, diskCache = diskCache)

        // First fetch: miss -> renders from platform and writes through to disk.
        val first = factory.create(mail, Options(context, size = Size(48, 48)), dummyLoader).fetch()
        assertNotNull(first)
        assertEquals(listOf(mail), guardPlatform.loads)
        assertTrue(diskCache.totalSizeBytes() > 0L)

        // Second fetch with a fresh pipeline (memory empty): disk hit -> platform is not called again.
        guardPlatform.loads.clear()
        val freshPipeline = IconPipeline(guardPlatform, diskCache = diskCache, privateProfileGuard = guard)
        val freshFactory = AppIconFetcher.Factory(freshPipeline, defaultSizePx = 48, diskCache = diskCache)
        val second = freshFactory.create(mail, Options(context, size = Size(48, 48)), dummyLoader).fetch()
        assertNotNull(second)
        assertTrue(guardPlatform.loads.isEmpty())

        // Private app: never writes to disk.
        val sizeBeforePrivate = diskCache.totalSizeBytes()
        freshFactory.create(privateApp, Options(context, size = Size(48, 48)), dummyLoader).fetch()
        assertEquals(sizeBeforePrivate, diskCache.totalSizeBytes())
    }
}
