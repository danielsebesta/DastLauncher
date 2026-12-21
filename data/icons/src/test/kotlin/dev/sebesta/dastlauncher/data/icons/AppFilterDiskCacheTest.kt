package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AppFilterDiskCacheTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val catalog = IconPackCatalog(
        packageName = "pack.one",
        items = listOf(IconPackCatalog.Item("ComponentInfo{com.mail/com.mail.Main}", "mail")),
        calendars = listOf(IconPackCatalog.Calendar("ComponentInfo{com.cal/com.cal.Main}", "calendar_")),
        drawableNames = setOf("mail", "calendar_1"),
        readable = true,
        themed = true,
        stamp = "7:1700000000000",
    )

    @Test
    fun `a pack parsed once is read back whole while its version is unchanged`() {
        val cache = AppFilterDiskCache(folder.root)

        cache.write(catalog)

        assertEquals(catalog, cache.read("pack.one", "7:1700000000000"))
    }

    @Test
    fun `an updated pack is parsed again`() {
        val cache = AppFilterDiskCache(folder.root)
        cache.write(catalog)

        assertNull(cache.read("pack.one", "8:1700000999999"))
    }

    @Test
    fun `a damaged file is ignored`() {
        val cache = AppFilterDiskCache(folder.root)
        File(folder.root, "pack.one.filter").writeBytes(byteArrayOf(0, 0, 0, 1, 9))

        assertNull(cache.read("pack.one", "7:1700000000000"))
    }

    @Test
    fun `files of packs no longer installed are removed`() {
        val cache = AppFilterDiskCache(folder.root)
        cache.write(catalog)
        cache.write(catalog.copy(packageName = "pack.two"))

        cache.keepOnly(setOf("pack.two"))

        assertFalse(File(folder.root, "pack.one.filter").exists())
        assertTrue(File(folder.root, "pack.two.filter").exists())
    }
}
