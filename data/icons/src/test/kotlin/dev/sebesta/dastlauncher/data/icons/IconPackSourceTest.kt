package dev.sebesta.dastlauncher.data.icons

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class IconPackSourceTest {
    private val platform = FakeIconPackPlatform()
    private val source = IconPackSource(platform, Dispatchers.Unconfined, unwritableFilterCache())
    private val high = InstalledIconPack("pack.high", versionCode = 1, lastUpdateTime = 10, themed = false)
    private val themed = InstalledIconPack("pack.themed", versionCode = 3, lastUpdateTime = 30, themed = true)

    private fun appFilter(drawable: String = "high_icon") = """
        <resources>
          <item component="ComponentInfo{com.example.mail/com.example.mail.Main}" drawable="$drawable" />
          <calendar component="ComponentInfo{com.example.clock/com.example.clock.Main}" prefix="clock_" />
        </resources>
    """

    @Test
    fun `active packs come back in the chosen order with their parsed mapping`() {
        platform.packs = listOf(high, themed)
        platform.appFilters["pack.high"] = appFilter()
        platform.appFilters["pack.themed"] = appFilter("glyph_icon")
        platform.drawableLists["pack.high"] = """
            <resources><item drawable="high_icon" /><item drawable="extra" /></resources>
        """

        source.setActivePacks(listOf("pack.themed", "pack.high", "pack.gone"))
        source.refreshNow()

        val active = source.activeCatalogs.value
        assertEquals(listOf("pack.themed", "pack.high", "pack.gone"), active.map { it.packageName })
        assertTrue(active[0].themed)
        assertEquals(listOf("high_icon"), active[1].items.map { it.drawable })
        assertEquals(setOf("high_icon", "extra"), active[1].drawableNames)
        assertFalse(active[2].installed)
        assertEquals(listOf("pack.high", "pack.themed"), source.discoveredCatalogs.value.map { it.packageName })
        assertEquals("high_icon", runBlocking { source.previewDrawableName("pack.high") })
        assertEquals(null, runBlocking { source.previewDrawableName("pack.gone") })
    }

    @Test
    fun `without a drawable list the mapping names count as the pack drawables`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = appFilter()

        source.setActivePacks(listOf("pack.high"))
        source.refreshNow()

        val catalog = source.activeCatalogs.value.single()
        assertTrue("high_icon" in catalog.drawableNames)
        assertTrue("clock_1" in catalog.drawableNames)
        assertTrue("clock_31" in catalog.drawableNames)
    }

    @Test
    fun `an unchanged pack is not parsed again, a changed stamp is`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = appFilter()

        source.refreshNow()
        source.refreshNow()
        assertEquals(1, platform.appFilterOpens)

        platform.packs = listOf(high.copy(versionCode = 2))
        platform.appFilters["pack.high"] = appFilter("new_icon")
        source.refreshNow()

        assertEquals(2, platform.appFilterOpens)
        assertEquals(listOf("new_icon"), source.discoveredCatalogs.value.single().items.map { it.drawable })
    }

    @Test
    fun `invalidating a pack forgets and re-reads it, an unknown package changes nothing`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = appFilter()
        source.setActivePacks(listOf("pack.high"))
        source.refreshNow()
        val revisionAfterRefresh = source.revision.value

        source.invalidate("com.example.mail")
        assertEquals(revisionAfterRefresh, source.revision.value)
        assertTrue(platform.forgotten.isEmpty())

        platform.appFilters["pack.high"] = appFilter("changed_icon")
        source.invalidate("pack.high")
        source.refreshNow()

        assertEquals(listOf("pack.high"), platform.forgotten)
        assertEquals(listOf("changed_icon"), source.activeCatalogs.value.single().items.map { it.drawable })
    }

    @Test
    fun `an uninstalled active pack stays in place as not installed`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = appFilter()
        source.setActivePacks(listOf("pack.high"))
        source.refreshNow()

        platform.packs = emptyList()
        source.refreshNow()

        val catalog = source.activeCatalogs.value.single()
        assertFalse(catalog.installed)
        assertTrue(source.discoveredCatalogs.value.isEmpty())
    }

    @Test
    fun `a pack whose mapping cannot be read is unreadable, not fatal`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = "<resources><item component="

        source.setActivePacks(listOf("pack.high"))
        source.refreshNow()

        val catalog = source.activeCatalogs.value.single()
        assertFalse(catalog.readable)
        assertTrue(catalog.items.isEmpty())
    }

    @Test
    fun `a package scan failure keeps the last catalog and does not escape refresh`() {
        platform.packs = listOf(high)
        platform.appFilters["pack.high"] = appFilter()
        source.setActivePacks(listOf("pack.high"))
        source.refreshNow()
        val previous = source.activeCatalogs.value

        platform.installedPacksFailure = SecurityException("package access revoked")

        source.refreshNow()

        assertEquals(previous, source.activeCatalogs.value)
    }

    @Test
    fun `a pack removed while appfilter opens is isolated from other packs`() {
        val broken = high.copy(packageName = "pack.removed")
        platform.packs = listOf(broken, themed)
        platform.appFilterFailures[broken.packageName] =
            android.content.pm.PackageManager.NameNotFoundException(broken.packageName)
        platform.appFilters[themed.packageName] = appFilter("themed_icon")
        source.setActivePacks(listOf(broken.packageName, themed.packageName))

        source.refreshNow()

        val catalogs = source.activeCatalogs.value
        assertEquals(false, catalogs.first().readable)
        assertEquals(true, catalogs.last().readable)
        assertEquals(themed.packageName, catalogs.last().packageName)
    }

    @Test
    fun `package access security failure while appfilter opens marks only that pack unreadable`() {
        val broken = high.copy(packageName = "pack.denied")
        platform.packs = listOf(broken, themed)
        platform.appFilterFailures[broken.packageName] = SecurityException("resource access denied")
        platform.appFilters[themed.packageName] = appFilter("themed_icon")
        source.setActivePacks(listOf(broken.packageName, themed.packageName))

        source.refreshNow()

        val catalogs = source.activeCatalogs.value
        assertEquals(false, catalogs.first().readable)
        assertEquals(true, catalogs.last().readable)
    }
}
