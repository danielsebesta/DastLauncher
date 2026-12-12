package dev.sebesta.dastlauncher.data.search.contacts

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.search.ContactsPermission
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowApplication

/**
 * Without `READ_CONTACTS` the contacts provider throws `SecurityException` when opened (observed live on a Poco
 * X3 Pro while typing in search). The source must degrade to "no contacts" instead of crashing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "en-rGB")
internal class AndroidContactSourceTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val shadow: ShadowApplication =
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>())

    @Test
    fun `reading without the permission returns no contacts instead of throwing`() {
        shadow.denyPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        assertEquals(emptyList<ContactRecord>(), source.read())
    }

    @Test
    fun `collecting changes without the permission does not throw and never emits`() = runTest {
        shadow.denyPermissions(ContactsPermission.PERMISSION)
        val source = AndroidContactSource(context)

        val emission = withTimeoutOrNull(100) { source.changes.first() }

        assertNull(emission)
    }

    @Test
    fun `denying the permission after granting it makes reading return no contacts`() {
        val source = AndroidContactSource(context)

        shadow.grantPermissions(ContactsPermission.PERMISSION)
        shadow.denyPermissions(ContactsPermission.PERMISSION)

        assertEquals(emptyList<ContactRecord>(), source.read())
    }
}
