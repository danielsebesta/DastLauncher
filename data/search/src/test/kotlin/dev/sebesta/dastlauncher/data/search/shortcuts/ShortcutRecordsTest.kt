package dev.sebesta.dastlauncher.data.search.shortcuts

import android.content.Context
import android.content.pm.ShortcutInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ShortcutRecordsTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun `copies of one shortcut from the same user and package become one record`() {
        val records = listOf(
            shortcut("shortcut_wallpaper", "Wallpaper"),
            shortcut("shortcut_wallpaper", "Wallpaper"),
            shortcut("shortcut_flashlight", "Flashlight"),
            shortcut("shortcut_wallpaper", "Wallpaper"),
        ).toShortcutRecords()

        assertEquals(listOf("shortcut_wallpaper", "shortcut_flashlight"), records.map { it.id })
    }

    @Test
    fun `a pinned or dynamic copy wins over a manifest one`() {
        val records = listOf(
            shortcut("wallpaper", "From the manifest"),
            shortcut("wallpaper", "Pinned", flags = FLAG_PINNED),
        ).toShortcutRecords()

        assertEquals(listOf("Pinned"), records.map { it.shortLabel })
    }

    @Test
    fun `among equal copies the most recently changed one wins`() {
        val records = listOf(
            shortcut("wallpaper", "Newer", flags = FLAG_DYNAMIC, changedAt = 2_000),
            shortcut("wallpaper", "Older", flags = FLAG_DYNAMIC, changedAt = 1_000),
        ).toShortcutRecords()

        assertEquals(listOf("Newer"), records.map { it.shortLabel })
    }

    private fun shortcut(id: String, label: String, flags: Int = 0, changedAt: Long = 0): ShortcutInfo {
        val info = ShortcutInfo.Builder(context, id).setShortLabel(label).build()
        ShortcutInfo::class.java.getMethod("addFlags", Int::class.javaPrimitiveType).invoke(info, flags)
        ShortcutInfo::class.java.getMethod("setTimestamp", Long::class.javaPrimitiveType).invoke(info, changedAt)
        return info
    }

    private companion object {
        const val FLAG_DYNAMIC = 1
        const val FLAG_PINNED = 2
    }
}
