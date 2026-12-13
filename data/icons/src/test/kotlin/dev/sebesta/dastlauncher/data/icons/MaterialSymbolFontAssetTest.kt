package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MaterialSymbolFontAssetTest {
    @Test
    fun `subset font is present and reasonably small`() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val size = context.resources.openRawResource(R.font.material_symbols_rounded_subset).use { it.readBytes().size }
        assertTrue(size in 1 until 300 * 1024)
        assertEquals(59, MaterialSymbolCatalog.all().size)
    }
}
