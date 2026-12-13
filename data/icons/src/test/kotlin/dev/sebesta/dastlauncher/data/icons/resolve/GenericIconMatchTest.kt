package dev.sebesta.dastlauncher.data.icons.resolve

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GenericIconMatchTest {
    @Test
    fun `generic keys run only after an exact match fails and follow lookup order`() {
        val pack = IconPackCatalog(
            packageName = PACK_HIGH,
            items = listOf(
                IconPackCatalog.Item(component(SAMPLE_PACKAGE, "com.example.other.Activity"), HIGH_ICON),
                IconPackCatalog.Item(":CAMERA", LOW_ICON),
                IconPackCatalog.Item(":PHONE", STATIC_ICON),
            ),
            drawableNames = setOf(HIGH_ICON, LOW_ICON, STATIC_ICON),
        )
        val cameraApp = "com.google.android.GoogleCamera"
        assertEquals(
            LOW_ICON,
            GenericIconMatch.drawable(pack, cameraApp, "$cameraApp.Camera"),
        )
        assertNull(GenericIconMatch.drawable(pack, SAMPLE_PACKAGE, SAMPLE_CLASS))
    }

    @Test
    fun `lookup order table prefers the first key in the spec list among suggestions`() {
        val keys = PackGenericIconKey.lookupOrder.map { it.token }
        assertEquals(
            listOf(
                ":FOLDER",
                ":PHONE",
                ":SMS",
                ":CAMERA",
                ":BROWSER",
                ":CALENDAR",
                ":CONTACTS",
                ":EMAIL",
                ":GALLERY",
                ":MAPS",
                ":MUSIC",
                ":NEWS",
                ":NOTES",
                ":SETTINGS",
                ":TODO",
            ),
            keys,
        )
    }
}
