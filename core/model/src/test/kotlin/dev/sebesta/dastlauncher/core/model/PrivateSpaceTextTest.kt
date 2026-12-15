package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * App index spec rule 65: the private space and its entries print a type name and counts, never a label, so nothing of
 * a private app reaches a log line, an exception message or a test-failure message.
 */
class PrivateSpaceTextTest {
    private val secret = AppEntry(
        id = AppEntryId(packageName = "com.$SENTINEL", activityName = "$SENTINEL.Main", profileSerial = PRIVATE_SERIAL),
        label = SENTINEL,
        profileKind = ProfileKind.Private,
        section = "S",
    )

    @Test
    fun `a private entry prints neither its label nor its package`() {
        val text = secret.toString()

        assertFalse(text.contains(SENTINEL))
        assertFalse(text.contains("com.$SENTINEL"))
        assertTrue(text.contains(ProfileKind.Private.name))
        assertTrue(text.contains("count=1"))
    }

    @Test
    fun `the private badge prints a type name and a count`() {
        val text = PrivateEntryBadge.toString()

        assertEquals("PrivateEntryBadge(count=1)", text)
        assertFalse(text.contains(SENTINEL))
    }

    @Test
    fun `the private space prints its entry count and nothing of the entries`() {
        val space = PrivateSpace(
            serial = PRIVATE_SERIAL,
            isLocked = false,
            isHiddenWhenLocked = null,
            entries = listOf(secret),
        )
        val text = space.toString()

        assertFalse(text.contains(SENTINEL))
        assertTrue(text.contains("entryCount=1"))
    }

    private companion object {
        const val SENTINEL = "SENTINEL-LEAK"
        const val PRIVATE_SERIAL = 11L
    }
}
