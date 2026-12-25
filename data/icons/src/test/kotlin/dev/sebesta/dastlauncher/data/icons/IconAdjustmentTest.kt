package dev.sebesta.dastlauncher.data.icons

import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceSource
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversionSource
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.resolve.toPerAppIconChoice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class IconAdjustmentTest {
    @get:Rule
    val compose = createComposeRule()

    private val platform = FakeIconPlatform()
    private val id = AppEntryId("com.example.dot", "com.example.dot.Main", 0L)
    private val request = IconRequest(id, IconMask.None, IconStyle.Monochrome, sizePx = 120)
    private val steps = (50..150 step 25).map { IconConversion(glyphScalePercent = it, outlinePercent = it / 2) }

    @Test
    fun `the preview is the picture that will be drawn once the step is saved`() = runTest {
        platform.icons[id] = { dot() }
        val adjustment = IconPipeline(platform).adjust(id)

        (steps + IconConversion.NEUTRAL).forEach { step ->
            val saved = object : PerAppIconChoiceSource {
                override fun storedChoice(id: AppEntryId): PerAppIconChoice = step.toPerAppIconChoice()
            }
            val drawn = checkNotNull(IconPipeline(platform, choiceSource = saved).render(request))

            assertTrue("$step", checkNotNull(adjustment.render(request, step)).bitmap.sameAs(drawn.bitmap))
        }
    }

    @Test
    fun `going back to original colors draws the same picture as the first time`() = runTest {
        platform.icons[id] = { dot() }
        val adjustment = IconPipeline(platform).adjust(id)
        val masked = request.copy(mask = IconMask.System)
        val original = IconConversion(source = IconConversionSource.ColourIcon)

        val first = checkNotNull(adjustment.render(masked, original))
        adjustment.render(masked, IconConversion(source = IconConversionSource.AdaptiveForeground))
        val again = checkNotNull(adjustment.render(masked, original))

        assertTrue(first.bitmap.sameAs(again.bitmap))
    }

    @Test
    fun `the app's icon is read from the system once for all steps`() = runTest {
        platform.icons[id] = { dot() }
        val adjustment = IconPipeline(platform).adjust(id)

        steps.forEach { adjustment.render(request, it) }

        assertEquals(1, platform.loads.size)
    }

    @Test
    fun `an app updated behind the page is read again`() {
        val revisions = MutableStateFlow(1)
        var adjusters = 0
        val preview = PreviewAppIconLoader(ApplicationProvider.getApplicationContext())
        val loader = object : AppIconLoader by preview, IconAdjuster {
            override val revision = revisions

            override fun revisionOf(packageName: String) = revisions.value

            override fun adjust(id: AppEntryId): IconAdjustment {
                adjusters++
                return IconAdjustment { _, _ -> null }
            }
        }
        compose.setContent {
            DastLauncherTheme {
                CompositionLocalProvider(LocalIconAdjustment provides IconConversion(invert = true)) {
                    ProvideAppIconLoader(loader) { AppIcon(id = id, label = "Dot") }
                }
            }
        }
        compose.waitForIdle()

        revisions.value = 2
        compose.waitForIdle()

        assertEquals(2, adjusters)
    }

    @Test
    fun `a step that comes during drawing waits for it and only the newest one is drawn next`() {
        val drawing = CompletableDeferred<Unit>()
        val drawn = mutableListOf<Int>()
        val preview = PreviewAppIconLoader(ApplicationProvider.getApplicationContext())
        val loader = object : AppIconLoader by preview, IconAdjuster {
            override fun adjust(id: AppEntryId) = IconAdjustment { _, conversion ->
                drawn += conversion.glyphScalePercent
                drawing.await()
                null
            }
        }
        var size by mutableIntStateOf(60)
        compose.setContent {
            DastLauncherTheme {
                CompositionLocalProvider(LocalIconAdjustment provides IconConversion(glyphScalePercent = size)) {
                    ProvideAppIconLoader(loader) { AppIcon(id = id, label = "Dot") }
                }
            }
        }
        compose.waitForIdle()

        listOf(70, 80, 90).forEach { step ->
            size = step
            compose.waitForIdle()
        }
        assertEquals(listOf(60), drawn)

        drawing.complete(Unit)
        compose.waitForIdle()
        assertEquals(listOf(60, 90), drawn)
    }

    private fun dot(): Drawable = AdaptiveIconDrawable(
        ColorDrawable(Color.WHITE),
        InsetDrawable(GradientDrawable().apply { setColor(Color.BLACK) }, 0.35f),
    )
}
