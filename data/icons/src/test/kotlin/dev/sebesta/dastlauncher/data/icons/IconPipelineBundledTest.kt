package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceSource
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconPipelineBundledTest {
    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val platform = FakeIconPlatform()
    private val entry = AppEntryId("com.example", "Main", profileSerial = 0)
    private val faces = BundledGlyphTypefaces(context)

    @Test
    fun `a stored symbol choice renders through the pipeline`() {
        val pipeline = IconPipeline(
            platform,
            choiceSource = FixedChoice(PerAppIconChoice.BundledSymbol("settings")),
            glyphTypefaces = faces,
        )
        val rendered = checkNotNull(
            pipeline.render(
                IconRequest(
                    entry,
                    IconMask.None,
                    IconStyle.Colour,
                    sizePx = 48,
                    glyphTintPalette = IconGlyphTintPalette.Untinted.copy(onPrimaryContainer = 0xFF112233.toInt()),
                ),
            ),
        )
        assertEquals(AppIconKind.Symbol, rendered.kind)
        assertEquals(AppIconKind.Symbol, pipeline.kindOf(entry, IconStyle.Colour))
    }

    private class FixedChoice(private val choice: PerAppIconChoice) : PerAppIconChoiceSource {
        override fun storedChoice(id: AppEntryId): PerAppIconChoice = choice
    }
}
