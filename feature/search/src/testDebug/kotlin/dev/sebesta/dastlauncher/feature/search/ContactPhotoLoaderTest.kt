package dev.sebesta.dastlauncher.feature.search

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import coil3.decode.DataSource
import coil3.request.ErrorResult
import coil3.request.SuccessResult
import dev.sebesta.dastlauncher.data.search.ContactPhotoOpener
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ContactPhotoLoaderTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun photoStreamIsIgnoredWithoutReadContactsPermission() = runTest {
        var openCalls = 0
        val opener = ContactPhotoOpener {
            openCalls++
            ByteArrayInputStream(pngBytes(Color.BLUE))
        }
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = opener,
            dispatcher = Dispatchers.Unconfined,
            hasPermission = { false },
        )
        val request = loader.imageRequest(
            context = context,
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/1",
            photoUri = "content://com.android.contacts/contacts/1/photo",
            photoId = "10",
            sizePx = ICON_PX,
        )!!

        val result = loader.imageLoader!!.execute(request)

        assertTrue(result is ErrorResult)
        assertEquals(0, openCalls)
    }

    @Test
    fun cacheIsInMemoryOnlyRefusesDiskWritesAndKeysByLookupUriPlusPhotoId() = runTest {
        val before = filesUnder(context.cacheDir) + filesUnder(context.filesDir)
        var openCalls = 0
        val opener = ContactPhotoOpener {
            openCalls++
            ByteArrayInputStream(pngBytes(Color.BLUE))
        }
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = opener,
            dispatcher = Dispatchers.Unconfined,
            hasPermission = { true },
        )
        assertNull(loader.imageLoader!!.diskCache)

        val lookupUri = "content://com.android.contacts/contacts/lookup/petr/1"
        val photoUri = "content://com.android.contacts/contacts/1/photo"
        val firstRequest = loader.imageRequest(context, lookupUri, photoUri, photoId = "10", sizePx = ICON_PX)!!
        val firstResult = loader.imageLoader!!.execute(firstRequest)
        assertTrue(firstResult is SuccessResult)
        assertEquals(1, openCalls)

        // Same lookup URI + photo id hits the in-memory cache without reopening the stream.
        val secondResult = loader.imageLoader!!.execute(firstRequest)
        assertTrue(secondResult is SuccessResult)
        assertEquals(DataSource.MEMORY_CACHE, (secondResult as SuccessResult).dataSource)
        assertEquals(1, openCalls)

        // Changing photoId misses the cache and reloads.
        val updatedPhotoRequest = loader.imageRequest(context, lookupUri, photoUri, photoId = "11", sizePx = ICON_PX)!!
        val updatedResult = loader.imageLoader!!.execute(updatedPhotoRequest)
        assertTrue(updatedResult is SuccessResult)
        assertEquals(2, openCalls)

        // Different lookup URI gets its own cache slot.
        val otherContactRequest = loader.imageRequest(
            context = context,
            lookupUri = "content://com.android.contacts/contacts/lookup/eva/2",
            photoUri = photoUri,
            photoId = "10",
            sizePx = ICON_PX,
        )!!
        val otherResult = loader.imageLoader!!.execute(otherContactRequest)
        assertTrue(otherResult is SuccessResult)
        assertEquals(3, openCalls)

        assertEquals(before, filesUnder(context.cacheDir) + filesUnder(context.filesDir))
        assertEquals(emptyList<File>(), imageFilesUnder(context.cacheDir) + imageFilesUnder(context.filesDir))
    }

    @Test
    fun missingOrCorruptPhotoStreamFailsSafelyWithoutWritingToDisk() = runTest {
        val before = filesUnder(context.cacheDir) + filesUnder(context.filesDir)
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = ContactPhotoOpener { ByteArrayInputStream(byteArrayOf(1, 2, 3)) },
            dispatcher = Dispatchers.Unconfined,
            hasPermission = { true },
        )
        val request = loader.imageRequest(
            context = context,
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/1",
            photoUri = "content://com.android.contacts/contacts/1/photo",
            photoId = "10",
            sizePx = ICON_PX,
        )!!

        val result = loader.imageLoader!!.execute(request)

        assertTrue(result is ErrorResult)
        assertEquals(before, filesUnder(context.cacheDir) + filesUnder(context.filesDir))
    }

    @Test
    fun requestToStringRedactsLookupUriPhotoUriAndPhotoId() {
        val request = ContactPhotoRequest(
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/1",
            photoUri = "content://com.android.contacts/contacts/1/photo",
            photoId = "42",
        )
        val printed = request.toString()

        assertFalse(printed.contains("petr"))
        assertFalse(printed.contains("lookup"))
        assertFalse(printed.contains("photo"))
        assertFalse(printed.contains("42"))
    }

    private fun pngBytes(color: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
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
        const val ICON_PX = 80
        val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "gif", "bmp", "heic", "heif")
    }
}
