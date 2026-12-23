package dev.sebesta.dastlauncher.data.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShortcutKeyTest {
    @Test
    fun `the package is read back from a stable id whatever the shortcut id holds`() {
        val key = ShortcutKey("com.mail", "compose:1:com.other", ProfileKind.Work)

        assertEquals("shortcut:Work:8:com.mail:19:compose:1:com.other", key.stableId)
        assertEquals("com.mail", ShortcutKey.packageOf(key.stableId))
    }

    @Test
    fun `anything else has no package`() {
        listOf("", "com.mail/Main/0", "app:0:8:com.mail", "shortcut:Work:x:com.mail").forEach {
            assertNull(ShortcutKey.packageOf(it))
        }
    }
}
