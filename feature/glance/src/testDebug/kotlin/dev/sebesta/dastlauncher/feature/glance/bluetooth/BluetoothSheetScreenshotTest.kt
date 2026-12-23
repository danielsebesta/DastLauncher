package dev.sebesta.dastlauncher.feature.glance.bluetooth

import android.view.View
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.model.BluetoothDeviceIcon
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1000dp-xhdpi")
internal class BluetoothSheetScreenshotTest(
    private val state: Scene,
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
                DastLauncherTheme(themeMode = if (variant.darkTheme) ThemeMode.Dark else ThemeMode.Light) {
                    Surface(modifier = Modifier.fillMaxSize().testTag(SHEET_TAG)) { state.Content() }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SHEET_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SHEET_TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/BluetoothSheet_${state.name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    internal enum class Scene(val content: @Composable () -> Unit) {
        Devices({ BluetoothDeviceSheetContent(state = sheet, onEvent = {}) }),
        Editor({ BluetoothOverrideEditor(device = car, onSave = {}, onCancel = {}) }),
        ;

        @Composable
        fun Content() = content()
    }

    companion object {
        private const val SHEET_TAG = "bluetooth sheet"

        private val variants = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        )

        private fun device(address: String, name: String, icon: BluetoothDeviceIcon, battery: Int?) =
            BluetoothGlanceDevice(address, name, icon, battery, alias = null, manualIcon = null, pinned = false)

        private val car = device("A", "MEDIA NAV", BluetoothDeviceIcon.Car, battery = null)

        private val sheet = BluetoothSheetState(
            enabled = true,
            access = BluetoothAccess.Granted,
            adapterOn = true,
            devices = listOf(
                car,
                device("B", "Mi Smart Band 8", BluetoothDeviceIcon.Watch, battery = 64),
                device("C", "Pixel Buds", BluetoothDeviceIcon.Earbuds, battery = 80),
            ),
        )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> =
            Scene.entries.flatMap { scene -> variants.map { variant -> arrayOf(scene, variant) } }
    }
}
