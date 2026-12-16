package dev.sebesta.dastlauncher.feature.search

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.ContactPhotoOpener
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme
import dev.sebesta.dastlauncher.feature.search.ui.ContactPhotoLoader
import dev.sebesta.dastlauncher.feature.search.ui.ContactResultRow
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class ContactResultRowTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun nullPhotoFallsBackToMonogramAndNeverOpensStream() {
        var openCalls = 0
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = ContactPhotoOpener {
                openCalls++
                null
            },
            dispatcher = Dispatchers.Unconfined,
        )
        val row = SearchRow.Contact(
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/1",
            name = "Petr Novák",
            number = "777 123 456",
            usageKey = null,
            photoUri = null,
            photoId = null,
        )

        composeRule.setContent {
            SearchPreviewTheme {
                ContactResultRow(row = row, highlighted = false, onClick = {}, photoLoader = loader)
            }
        }

        composeRule.onNodeWithText("P", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Petr Novák").assertIsDisplayed()
        assertEquals(0, openCalls)
    }

    @Test
    fun deniedPermissionOrUnreadablePhotoFallsBackToMonogram() {
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = ContactPhotoOpener { null },
            dispatcher = Dispatchers.Unconfined,
            hasPermission = { false },
        )
        val row = SearchRow.Contact(
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/1",
            name = "Petr Novák",
            number = "777 123 456",
            usageKey = null,
            photoUri = "content://com.android.contacts/contacts/1/photo",
            photoId = "1",
        )

        composeRule.setContent {
            SearchPreviewTheme {
                ContactResultRow(row = row, highlighted = false, onClick = {}, photoLoader = loader)
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("P", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun contactWithPhotoRendersPhotoInIconSlotAtSameRowHeightAsRowWithoutPhoto() {
        val loader = ContactPhotoLoader.create(
            context = context,
            photoOpener = ContactPhotoOpener { ByteArrayInputStream(pngBytes(Color.BLUE)) },
            dispatcher = Dispatchers.Unconfined,
            hasPermission = { true },
        )
        val withoutPhoto = SearchRow.Contact(
            lookupUri = "content://com.android.contacts/contacts/lookup/anna/1",
            name = "Anna Malá",
            number = "777 000 111",
            usageKey = null,
            photoUri = null,
            photoId = null,
        )
        val withPhoto = SearchRow.Contact(
            lookupUri = "content://com.android.contacts/contacts/lookup/petr/2",
            name = "Petr Novák",
            number = "777 123 456",
            usageKey = null,
            photoUri = "content://com.android.contacts/contacts/2/photo",
            photoId = "77",
        )

        composeRule.setContent {
            SearchPreviewTheme {
                Column {
                    Box(Modifier.testTag(TAG_WITHOUT_PHOTO)) {
                        ContactResultRow(row = withoutPhoto, highlighted = false, onClick = {}, photoLoader = loader)
                    }
                    Box(Modifier.testTag(TAG_WITH_PHOTO)) {
                        ContactResultRow(row = withPhoto, highlighted = false, onClick = {}, photoLoader = loader)
                    }
                }
            }
        }
        composeRule.waitForIdle()

        // Monogram placeholder stays for the contact without photo, and is replaced for the one with photo.
        composeRule.onNodeWithText("A", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("P", useUnmergedTree = true).assertDoesNotExist()

        val withoutBounds = composeRule.onNodeWithTag(TAG_WITHOUT_PHOTO).getBoundsInRoot()
        val withBounds = composeRule.onNodeWithTag(TAG_WITH_PHOTO).getBoundsInRoot()
        assertEquals(withoutBounds.bottom - withoutBounds.top, withBounds.bottom - withBounds.top)

        val bitmap = composeRule.onNodeWithTag(TAG_WITH_PHOTO).captureToImage().asAndroidBitmap()
        assertTrue("Expected photo pixels to be drawn in ContactResultRow", containsBluePixel(bitmap))
    }

    private fun containsBluePixel(bitmap: Bitmap): Boolean {
        for (y in 0 until bitmap.height) {
            for (x in 0 until bitmap.width) {
                val pixel = bitmap.getPixel(x, y)
                if (Color.blue(pixel) > 200 && Color.red(pixel) < 50 && Color.green(pixel) < 50) {
                    return true
                }
            }
        }
        return false
    }

    private fun pngBytes(color: Int): ByteArray {
        val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888).apply { eraseColor(color) }
        return ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
    }

    private companion object {
        const val TAG_WITHOUT_PHOTO = "without_photo"
        const val TAG_WITH_PHOTO = "with_photo"
    }
}
