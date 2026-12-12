package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * Notifications spec rule 35 and search spec rule 72: the shared loader for avatars, album art and contact photos has
 * no disk cache, so loading through it leaves no picture under the app's cache or files directory.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SharedImageLoaderTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val loader = createSharedImageLoader(context, Dispatchers.Unconfined)

    @Test
    fun theSharedLoaderHasNoDiskCache() {
        assertNull(loader.diskCache)
    }

    @Test
    fun aLoadedPictureLeavesNoImageUnderTheCacheOrFilesDirectory() = runTest {
        val before = filesUnder(context.cacheDir) + filesUnder(context.filesDir)

        val result = loader.execute(ImageRequest.Builder(context).data(pngBytes()).build())

        assertTrue(result is SuccessResult)
        assertEquals(before, filesUnder(context.cacheDir) + filesUnder(context.filesDir))
        assertEquals(emptyList<File>(), imageFilesUnder(context.cacheDir) + imageFilesUnder(context.filesDir))
    }

    @Test
    fun aPictureThatCannotBeDecodedLeavesNoImageEither() = runTest {
        val result = loader.execute(ImageRequest.Builder(context).data(ByteArray(SENTINEL_BYTES)).build())

        assertTrue(result is ErrorResult)
        assertEquals(emptyList<File>(), imageFilesUnder(context.cacheDir) + imageFilesUnder(context.filesDir))
    }

    private fun pngBytes(): ByteArray {
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.RED) }
        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
    }

    private fun filesUnder(directory: File): List<File> =
        directory.walkTopDown().filter { it.isFile }.map { it.relativeTo(directory) }.sorted().toList()

    private fun imageFilesUnder(directory: File): List<File> =
        directory.walkTopDown().filter { it.isFile && it.extension.lowercase() in IMAGE_EXTENSIONS }.toList()

    private companion object {
        const val SENTINEL_BYTES = 32
        val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "gif", "bmp", "heic", "heif")
    }
}
