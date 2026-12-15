package dev.sebesta.dastlauncher.data.widgets

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PopupWidgetOwnerTest {
    @Test
    fun `keys round trip through fromKey`() {
        val owners = listOf(
            PopupWidgetOwner.App("com.example.app", 10L),
            PopupWidgetOwner.App("com.example.other", 0L),
            PopupWidgetOwner.Folder(42L),
        )

        owners.forEach { owner ->
            assertEquals(owner, PopupWidgetOwner.fromKey(owner.key))
        }
    }

    @Test
    fun `app and folder keys never collide`() {
        assertEquals("app:com.example.app:10", PopupWidgetOwner.App("com.example.app", 10L).key)
        assertEquals("folder:42", PopupWidgetOwner.Folder(42L).key)
    }

    @Test
    fun `fromKey rejects keys this version does not write`() {
        assertNull(PopupWidgetOwner.fromKey(""))
        assertNull(PopupWidgetOwner.fromKey("home_inline"))
        assertNull(PopupWidgetOwner.fromKey("folder:"))
        assertNull(PopupWidgetOwner.fromKey("folder:abc"))
        assertNull(PopupWidgetOwner.fromKey("app:com.example.app"))
        assertNull(PopupWidgetOwner.fromKey("app:com.example.app:notanumber"))
        assertNull(PopupWidgetOwner.fromKey("app::10"))
    }
}
