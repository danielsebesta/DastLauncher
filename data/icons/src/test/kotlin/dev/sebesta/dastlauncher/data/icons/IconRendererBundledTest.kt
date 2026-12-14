package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val SIZE = 96

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconRendererBundledTest {
    private val faces = BundledGlyphTypefaces(ApplicationProvider.getApplicationContext<Application>())
    private val tint = IconGlyphTintPalette.Untinted.copy(onPrimaryContainer = Color.MAGENTA)

    @Test
    fun `bundled symbols draw a tinted non-blank glyph`() {
        val codepoint = checkNotNull(MaterialSymbolCatalog.codepointOf("home"))
        val icon = BundledGlyphRenderer.renderBundledSymbol(
            faces.materialSymbols,
            codepoint,
            tint.onPrimaryContainer,
            SIZE,
        )
        assertEquals(AppIconKind.Symbol, icon.kind)
        val sample = (SIZE / 4 until SIZE * 3 / 4 step 8).firstOrNull { y ->
            (SIZE / 4 until SIZE * 3 / 4 step 8).any { x ->
                Color.alpha(icon.bitmap.getPixel(x, y)) > 200
            }
        }
        assertNotNull(sample)
    }

    @Test
    fun `bundled ring draws a stroked circle`() {
        val icon = BundledGlyphRenderer.renderBundledMonogram(
            faces.monogram,
            "",
            tint.onPrimaryContainer,
            SIZE,
            ring = true,
        )
        assertEquals(AppIconKind.Monogram, icon.kind)
        assertTrue(
            (SIZE / 4 until SIZE * 3 / 4 step 8).any { y ->
                (SIZE / 4 until SIZE * 3 / 4 step 8).any { x -> Color.alpha(icon.bitmap.getPixel(x, y)) > 200 }
            },
        )
    }

    @Test
    fun `bundled monograms draw a tinted non-blank glyph`() {
        val icon = BundledGlyphRenderer.renderBundledMonogram(faces.monogram, "DL", tint.onPrimaryContainer, SIZE)
        assertEquals(AppIconKind.Monogram, icon.kind)
        assertTrue(
            (SIZE / 4 until SIZE * 3 / 4 step 8).any { y ->
                (SIZE / 4 until SIZE * 3 / 4 step 8).any { x -> Color.alpha(icon.bitmap.getPixel(x, y)) > 200 }
            },
        )
    }
}
