package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import coil3.intercept.Interceptor
import coil3.request.ErrorResult
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ICON_TAG = "icon"
private const val LOAD_TIMEOUT_MILLIS = 5_000L

private const val NEAR_EDGE_DIVISOR = 10

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun makeTheWindowTransparent() {
        compose.runOnUiThread { compose.activity.window.setBackgroundDrawable(ColorDrawable(0)) }
    }

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val maps = AppEntryId("preview.maps", "Main", profileSerial = 0)
    private var plate = Color.Unspecified
    private var placeholder = Color.Unspecified
    private var onPlaceholder = Color.Unspecified

    private open class ControlledLoader(
        private val delegate: PreviewAppIconLoader,
        var kind: AppIconKind? = AppIconKind.Adaptive,
    ) : AppIconLoader by delegate {
        override val revision = MutableStateFlow(0)

        override fun revisionOf(packageName: String): Int = revision.value

        val asked = mutableListOf<AppEntryId>()

        override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? {
            asked += id
            return kind
        }
    }

    private fun show(loader: AppIconLoader?, shape: AppIconShape = AppIconShape.Circle, id: AppEntryId = maps) {
        compose.setContent {
            DastLauncherTheme {
                plate = MaterialTheme.colorScheme.surfaceContainerHighest
                placeholder = MaterialTheme.colorScheme.secondaryContainer
                onPlaceholder = MaterialTheme.colorScheme.onSecondaryContainer
                ProvideAppIconLoader(loader) {
                    AppIcon(id = id, label = "Maps", shape = shape, modifier = Modifier.testTag(ICON_TAG))
                }
            }
        }
    }

    private fun drawnIcon(): PixelMap {
        compose.waitUntil(timeoutMillis = LOAD_TIMEOUT_MILLIS) {
            val pixels = compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()
            val center = pixels[pixels.width / 2, pixels.height / 2]
            val argb = center.toArgb()
            center.alpha == 1f && argb != placeholder.toArgb() && argb != onPlaceholder.toArgb()
        }
        return compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()
    }

    private fun letterShown() = compose.onAllNodesWithText("M").fetchSemanticsNodes().isNotEmpty()

    @Test
    fun withoutALoaderTheFirstLetterStandsIn() {
        show(loader = null)

        assertTrue(letterShown())
    }

    @Test
    fun anAppThatHasAnIconShowsItAndNotTheLetter() {
        show(PreviewAppIconLoader(context))

        compose.waitForIdle()

        assertTrue(!letterShown())
    }

    @Test
    fun anAdaptiveIconInTheSystemShapeIsCutByTheDeviceMask() {
        show(PreviewAppIconLoader(context), AppIconShape.System, id = maps)

        val icon = drawnIcon()

        assertEquals(0f, icon[0, 0].alpha, 0f)
        assertEquals(1f, icon[icon.width / 2, icon.height / 2].alpha, 0f)
    }

    @Test
    fun aLegacyIconInTheSystemShapeIsDrawnAsTheAppMadeItWithNoPlate() {
        show(PreviewAppIconLoader(context), AppIconShape.System, id = maps.copy(activityName = "Odd"))

        val icon = drawnIcon()
        val nearTheEdge = icon[icon.width / NEAR_EDGE_DIVISOR, icon.height / 2]

        assertEquals(1f, nearTheEdge.alpha, 0f)
        assertNotEquals(plate.toArgb(), nearTheEdge.toArgb())
    }

    @Test
    fun aLegacyIconInAnotherShapeSitsOnAPlate() {
        show(PreviewAppIconLoader(context), AppIconShape.Circle, id = maps.copy(activityName = "Odd"))

        val icon = drawnIcon()

        assertEquals(plate.toArgb(), icon[icon.width / NEAR_EDGE_DIVISOR, icon.height / 2].toArgb())
    }

    @Test
    fun anAppWithNoIconToGiveShowsTheLetter() {
        show(ControlledLoader(PreviewAppIconLoader(context), kind = null))

        compose.waitForIdle()

        assertTrue(letterShown())
    }

    @Test
    fun aMemoryCachedBitmapIsDrawnOnTheFirstFrame() {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.RED) }
        val loader = object : ControlledLoader(PreviewAppIconLoader(context)) {
            override fun cachedKindOf(id: AppEntryId, style: IconStyle) = AppIconKind.Adaptive

            override fun cachedBitmap(
                id: AppEntryId,
                sizePx: Int,
                shape: AppIconShape,
                style: IconStyle,
                palette: dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette,
            ) = bitmap
        }
        show(loader)

        val pixels = compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()

        assertEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
        assertTrue(!letterShown())
    }

    @Test
    fun theSystemIsAskedForTheEntryItself() {
        val loader = ControlledLoader(PreviewAppIconLoader(context))
        show(loader)

        compose.waitForIdle()

        assertEquals(listOf(maps), loader.asked)
    }

    @Test
    fun anIconAlreadyOnScreenIsAskedForAgainWhenIconsAreForgotten() {
        val loader = ControlledLoader(PreviewAppIconLoader(context))
        show(loader)
        compose.waitForIdle()

        loader.revision.value = 1
        compose.waitForIdle()

        assertEquals(listOf(maps, maps), loader.asked)
    }

    @Test
    fun aForgottenIconKeepsItsPictureUntilTheNewOneIsReady() {
        val red = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.RED) }
        val reload = CompletableDeferred<AppIconKind?>()
        val loader = object : ControlledLoader(PreviewAppIconLoader(context)) {
            override fun cachedKindOf(id: AppEntryId, style: IconStyle) =
                if (revision.value == 0) AppIconKind.Adaptive else null

            override fun cachedBitmap(
                id: AppEntryId,
                sizePx: Int,
                shape: AppIconShape,
                style: IconStyle,
                palette: dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette,
            ) = red.takeIf { revision.value == 0 }

            override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? = reload.await()

            override val imageLoader: ImageLoader =
                ImageLoader.Builder(context).components { add(Interceptor { awaitCancellation() }) }.build()
        }
        show(loader)
        compose.waitForIdle()

        loader.revision.value = 1
        compose.waitForIdle()

        val pixels = compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
        assertTrue(!letterShown())
    }

    private class ShapeLoader(context: Application, private val shownIn: AppIconShape, failing: Boolean) :
        ControlledLoader(PreviewAppIconLoader(context)) {
        private val red = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply {
            eraseColor(android.graphics.Color.RED)
        }

        override fun cachedKindOf(id: AppEntryId, style: IconStyle) = AppIconKind.Adaptive

        override fun cachedBitmap(
            id: AppEntryId,
            sizePx: Int,
            shape: AppIconShape,
            style: IconStyle,
            palette: dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette,
        ) = red.takeIf { shape == shownIn }

        override val imageLoader: ImageLoader = ImageLoader.Builder(context).components {
            add(
                Interceptor { chain ->
                    if (failing) ErrorResult(null, chain.request, IllegalStateException()) else awaitCancellation()
                },
            )
        }.build()
    }

    private fun showChangingShape(loader: AppIconLoader, shape: MutableState<AppIconShape>) {
        compose.setContent {
            DastLauncherTheme {
                ProvideAppIconLoader(loader) {
                    AppIcon(id = maps, label = "Maps", shape = shape.value, modifier = Modifier.testTag(ICON_TAG))
                }
            }
        }
    }

    @Test
    fun aShapeChangeKeepsThePictureUntilTheIconInTheNewShapeIsReady() {
        val shape = mutableStateOf(AppIconShape.Circle)
        showChangingShape(ShapeLoader(context, AppIconShape.Circle, failing = false), shape)
        compose.waitForIdle()

        shape.value = AppIconShape.Squircle
        compose.waitForIdle()

        val pixels = compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()
        assertEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
        assertTrue(!letterShown())
    }

    @Test
    fun anIconThatFailsInTheNewShapeShowsTheLetterAndNotTheOldPicture() {
        val shape = mutableStateOf(AppIconShape.Circle)
        showChangingShape(ShapeLoader(context, AppIconShape.Circle, failing = true), shape)
        compose.waitForIdle()

        shape.value = AppIconShape.Squircle
        compose.waitUntil(timeoutMillis = LOAD_TIMEOUT_MILLIS) { letterShown() }

        val pixels = compose.onNodeWithTag(ICON_TAG).captureToImage().toPixelMap()
        assertNotEquals(Color.Red, pixels[pixels.width / 2, pixels.height / 2])
    }
}
