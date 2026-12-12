package dev.sebesta.dastlauncher.core.ui

import android.app.Application
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIconKind
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.IconStyle
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w360dp-h720dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val maps = AppEntryId("preview.maps", "Main", profileSerial = 0)

    /** The preview loader with the answers a test controls. */
    private class ControlledLoader(
        private val delegate: PreviewAppIconLoader,
        var kind: AppIconKind? = AppIconKind.Adaptive,
    ) : AppIconLoader by delegate {
        override val revision = MutableStateFlow(0)
        val asked = mutableListOf<AppEntryId>()

        override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? {
            asked += id
            return kind
        }
    }

    private fun show(loader: AppIconLoader?) {
        compose.setContent {
            DastLauncherTheme {
                ProvideAppIconLoader(loader) { AppIcon(id = maps, label = "Maps", shape = AppIconShape.Circle) }
            }
        }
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
    fun anAppWithNoIconToGiveShowsTheLetter() {
        show(ControlledLoader(PreviewAppIconLoader(context), kind = null))

        compose.waitForIdle()

        assertTrue(letterShown())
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
}
