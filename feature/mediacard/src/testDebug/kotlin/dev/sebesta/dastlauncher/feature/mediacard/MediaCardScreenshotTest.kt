@file:Suppress("MagicNumber") // Sample artwork pixels, not tokens. Test-only.

package dev.sebesta.dastlauncher.feature.mediacard

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewData
import dev.sebesta.dastlauncher.feature.mediacard.preview.MediaCardPreviewTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The stand-in wallpaper the shared variant is recorded on: busy for [ScreenshotVariant.LowContrast], dark for the
 * dark variants (including [ScreenshotVariant.DarkFontScale200], whose dark theme would otherwise fall through to
 * the light wallpaper).
 */
private val ScreenshotVariant.wallpaper: MediaCardTestWallpaper
    get() = when (this) {
        ScreenshotVariant.Dark, ScreenshotVariant.DarkFontScale200 -> MediaCardTestWallpaper.Dark
        ScreenshotVariant.LowContrast -> MediaCardTestWallpaper.Busy
        else -> MediaCardTestWallpaper.Light
    }

/**
 * Records the media card in playing, paused, no-art and long-title/multi-session states across light, dark,
 * 200 % font scale, RTL (with Arabic sample strings), in dark at 200 % font scale, a seeded colour scheme and a
 * low-contrast wallpaper that triggers the container scrim.
 *
 * Record with `./gradlew :feature:mediacard:recordRoborazziDebug`; any other test run compares against the
 * goldens in `src/test/screenshots`.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xhdpi")
internal class MediaCardScreenshotTest(
    private val screenState: ScreenState,
    private val variant: ScreenshotVariant,
) {
    @get:Rule
    val composeRule = createComposeRule()

    private var hostView: View? = null

    @Test
    fun matchesGolden() {
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                MediaCardPreviewTheme(
                    darkTheme = variant.darkTheme,
                    wallpaper = variant.wallpaper.hint,
                    seedColor = variant.seedColorArgb?.let { Color(it.toInt()) } ?: DefaultSeedColor,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(variant.wallpaper.paint))
                            .testTag(CARD_TAG),
                    ) {
                        MediaCard(
                            state = screenState.state(sampleArtwork(), rtl = variant == ScreenshotVariant.Rtl),
                            onEvent = {},
                            modifier = Modifier.padding(Spacing.Large),
                        )
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(CARD_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(CARD_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/${screenState.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    private fun sampleArtwork(): ImageBitmap {
        val bitmap = Bitmap.createBitmap(ARTWORK_SIZE_PX, ARTWORK_SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(0x3A, 0x4A, 0x6B) }
        val disc = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(0xD4, 0x70, 0x3F) }
        val stripe = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(0xE8, 0xC9, 0x7A) }
        canvas.drawRect(0f, 0f, ARTWORK_SIZE_PX.toFloat(), ARTWORK_SIZE_PX.toFloat(), background)
        canvas.drawCircle(ARTWORK_SIZE_PX * 0.38f, ARTWORK_SIZE_PX * 0.38f, ARTWORK_SIZE_PX * 0.22f, disc)
        canvas.drawRect(0f, ARTWORK_SIZE_PX * 0.72f, ARTWORK_SIZE_PX.toFloat(), ARTWORK_SIZE_PX * 0.84f, stripe)
        return bitmap.asImageBitmap()
    }

    internal enum class ScreenState {
        Playing {
            override fun state(artwork: ImageBitmap, rtl: Boolean): MediaCardState =
                MediaCardPreviewData.playing.copy(albumArt = artwork, sessionSwitcherLabel = null).localized(rtl)
        },
        Paused {
            override fun state(artwork: ImageBitmap, rtl: Boolean): MediaCardState =
                MediaCardPreviewData.playing.copy(
                    albumArt = artwork,
                    sessionSwitcherLabel = null,
                    transport = MediaCardPreviewData.playing.transport.copy(isPlaying = false),
                ).localized(rtl)
        },
        NoArt {
            override fun state(artwork: ImageBitmap, rtl: Boolean): MediaCardState =
                MediaCardPreviewData.playing.copy(
                    albumArt = null,
                    showAlbumArt = true,
                    sessionSwitcherLabel = null,
                ).localized(rtl)
        },
        LongTitleAndMultiSession {
            override fun state(artwork: ImageBitmap, rtl: Boolean): MediaCardState =
                MediaCardPreviewData.playing.copy(
                    title = LONG_TITLE_CZECH,
                    artist = LONG_ARTIST_CZECH,
                    albumArt = artwork,
                    sessionSwitcherLabel = "1/2",
                ).localized(rtl, long = true)
        },
        ;

        abstract fun state(artwork: ImageBitmap, rtl: Boolean): MediaCardState

        fun MediaCardState.localized(rtl: Boolean, long: Boolean = false): MediaCardState =
            if (!rtl) {
                this
            } else if (long) {
                copy(title = LONG_TITLE_ARABIC, artist = LONG_ARTIST_ARABIC)
            } else {
                copy(title = TITLE_ARABIC, artist = ARTIST_ARABIC)
            }
    }

    companion object {
        private const val CARD_TAG = "media card"
        private const val ARTWORK_SIZE_PX = 120
        private const val LONG_TITLE_CZECH =
            "Velmi dlouhý český název skladby, který se musí zalomit na více řádků"
        private const val LONG_ARTIST_CZECH = "Umělec s opravdu dlouhým jménem a dalšími slovy"
        private const val TITLE_ARABIC = "أغنية منتصف الليل"
        private const val ARTIST_ARABIC = "فنان عربي"
        private const val LONG_TITLE_ARABIC = "عنوان أغنية عربية طويل جدًا يلتف على عدة أسطر عند التكبير"
        private const val LONG_ARTIST_ARABIC = "اسم فنان عربي طويل مع كلمات إضافية أخرى"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = ScreenState.entries.flatMap { state ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
                ScreenshotVariant.DarkFontScale200,
                ScreenshotVariant.LowContrast,
                ScreenshotVariant.SeedColour,
            ).map { variant -> arrayOf(state, variant) }
        }
    }
}
