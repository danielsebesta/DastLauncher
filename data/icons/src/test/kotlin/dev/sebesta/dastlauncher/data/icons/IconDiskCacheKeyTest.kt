package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class IconDiskCacheKeyTest {
    private val request = IconRequest(
        AppEntryId("com.example.keyboard", "Main", 0L),
        IconMask.None,
        IconStyle.Monochrome,
        sizePx = 48,
    )

    @Test
    fun `a newer pipeline does not find the icons an older one drew`() {
        val older = IconDiskCacheKey.of(
            request,
            packageLastUpdateTime = 1L,
            packRevision = "",
            pipelineVersion = "glyph-v6",
        )
        val current = IconDiskCacheKey.of(request, packageLastUpdateTime = 1L, packRevision = "")

        assertNotEquals(older.fileName, current.fileName)
        assertEquals(current, IconDiskCacheKey.of(request, packageLastUpdateTime = 1L, packRevision = ""))
    }
}
