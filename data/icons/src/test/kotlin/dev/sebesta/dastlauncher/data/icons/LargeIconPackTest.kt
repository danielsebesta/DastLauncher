package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolveRequest
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolver
import dev.sebesta.dastlauncher.data.icons.resolve.ResolvedIcon
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

@RunWith(RobolectricTestRunner::class)
class LargeIconPackTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val platform = FakeIconPackPlatform().apply {
        packs = listOf(
            InstalledIconPack(PACK, versionCode = 1, lastUpdateTime = 1, themed = false, label = "Large"),
        )
        appFilters[PACK] = largeAppFilter()
    }
    private val source by lazy { sourceOnDisk() }

    private fun sourceOnDisk() =
        IconPackSource(platform, Dispatchers.Unconfined, AppFilterDiskCache(folder.root))

    private fun largeAppFilter() = buildString {
        append("""<resources><iconback img1="back"/><scale factor="0.8"/>""")
        repeat(ENTRIES) { i ->
            appendLine(
                """<item component="ComponentInfo{com.app$i/com.app$i.Main}" drawable="icon_${i % DRAWABLES}"/>""",
            )
        }
        append("""<item component=":CAMERA" drawable="icon_7"/></resources>""")
    }

    private fun resolve(id: AppEntryId) = IconResolver.resolve(
        IconResolveRequest(
            packageName = id.packageName,
            className = id.activityName,
            apiLevel = 36,
            packs = source.activeCatalogs.value,
            dayOfMonth = 1,
        ),
    )

    private fun assertQuick(limit: Duration, block: () -> Unit) {
        val took = measureTime(block)
        assertTrue("took $took", took < limit)
    }

    @Test
    fun `a pack with tens of thousands of entries is chosen and answers for every app at once`() {
        assertQuick(limit = 10.seconds) {
            source.setActivePacks(listOf(PACK))
            source.refreshNow()
            repeat(APPS) { app ->
                val i = ENTRIES - 1 - app
                val icon = resolve(AppEntryId("com.app$i", "com.app$i.Main", 0L))
                assertEquals(ResolvedIcon.PackDrawable(PACK, "icon_${i % DRAWABLES}", themed = false), icon)
            }
        }
        assertEquals(ENTRIES + 1, source.activeCatalogs.value.single().items.size)
        assertEquals(1, platform.appFilterOpens)
    }

    @Test
    fun `a large pack comes back whole from the disk cache`() {
        source.setActivePacks(listOf(PACK))
        source.refreshNow()

        val restarted = sourceOnDisk()
        restarted.setActivePacks(listOf(PACK))
        restarted.refreshNow()

        assertEquals(1, platform.appFilterOpens)
        assertEquals(source.activeCatalogs.value, restarted.activeCatalogs.value)
    }

    @Test
    fun `switching away and back reads the pack once and redraws the icons each time`() {
        source.setActivePacks(listOf(PACK))
        val chosen = source.activeCatalogs.value.single()
        val first = source.revision.value

        source.setActivePacks(emptyList())
        source.setActivePacks(listOf(PACK))

        assertSame(chosen, source.activeCatalogs.value.single())
        assertEquals(first + 2, source.revision.value)
        assertEquals(1, platform.appFilterOpens)
    }

    @Test
    fun `looking the packs up again leaves the shown icons alone`() {
        source.setActivePacks(listOf(PACK))
        val revision = source.revision.value
        val shown = source.activeCatalogs.value.single()
        val lookUps = platform.lookUps

        source.refreshNow()

        assertEquals(lookUps + 1, platform.lookUps)
        assertSame(shown, source.activeCatalogs.value.single())
        assertEquals(revision, source.revision.value)
    }

    @Test
    fun `an update of a pack that only single apps use redraws the icons`() {
        source.refreshNow()
        val before = source.revision.value

        platform.packs = platform.packs.map { it.copy(lastUpdateTime = 2) }
        source.refreshNow()

        assertEquals(before + 1, source.revision.value)
    }

    private companion object {
        const val PACK = "com.example.whiteicons"
        const val ENTRIES = 36_000
        const val DRAWABLES = 7_000
        const val APPS = 300
    }
}
