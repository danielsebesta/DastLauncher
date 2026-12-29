package dev.sebesta.dastlauncher.feature.widgets.ui

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.FakeWidgetManagerGateway
import dev.sebesta.dastlauncher.feature.widgets.FakeWidgetProfiles
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetStackRecord
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper
import dev.sebesta.dastlauncher.feature.widgets.placement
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
@Config(sdk = [34], qualifiers = "w360dp-h720dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetStackHapticsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val vibrations = mutableListOf<HapticFeedbackType>()
    private val pages = mutableListOf<Int>()
    private var members by mutableStateOf(List(3) { placement(uuid = "widget$it", appWidgetId = it + 1) })

    @Test
    fun aTappedDotTicksOnceEvenAcrossSeveralPages() {
        show()

        tapPage(3)

        assertEquals(2, pages.last())
        assertEquals(listOf(HapticFeedbackType.SegmentTick), vibrations)
    }

    @Test
    fun tappingTheCurrentDotStaysSilent() {
        show()

        tapPage(1)

        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun aSwipeTicksOnce() {
        show()

        swipeToNextPage()

        assertEquals(1, pages.last())
        assertEquals(listOf(HapticFeedbackType.SegmentTick), vibrations)
    }

    @Test
    fun tapsAndSwipesStaySilentWhenHapticsAreOff() {
        show(hapticsEnabled = false)

        swipeToNextPage()
        tapPage(3)

        assertEquals(2, pages.last())
        assertTrue(vibrations.isEmpty())
    }

    @Test
    fun losingTheLastPageMovesBackSilently() {
        show(selectedPage = 2)

        compose.runOnIdle { members = members.dropLast(1) }
        compose.waitForIdle()

        assertEquals(1, pages.last())
        assertTrue(vibrations.isEmpty())
    }

    private fun show(selectedPage: Int = 0, hapticsEnabled: Boolean = true) {
        val session = emptySession()
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                vibrations += hapticFeedbackType
            }
        }
        val actions = HomeInlineSlotActions(
            onOptions = {},
            onReplace = {},
            onRemove = {},
            onStackPageSelected = { _, page -> pages += page },
        )
        compose.setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                DastLauncherTheme(hapticsEnabled = hapticsEnabled) {
                    WidgetStackHost(
                        stack = WidgetStackRecord(
                            id = "stack",
                            surface = WidgetSurface.HomeInline,
                            sortOrder = 0,
                            selectedPage = selectedPage,
                            memberUuids = members.map { it.uuid },
                        ),
                        members = members,
                        session = session,
                        windowHeightDp = 720,
                        density = 1f,
                        actions = actions,
                        onViewReady = { _, _ -> },
                        onTouchDown = {},
                        onBoundsChange = {},
                        modifier = Modifier.fillMaxWidth().testTag(STACK_TAG),
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun tapPage(number: Int) {
        compose.onNode(hasContentDescription("Page $number of ${members.size}") and hasClickAction()).performClick()
        compose.waitForIdle()
    }

    private fun swipeToNextPage() {
        compose.onNodeWithTag(STACK_TAG).performTouchInput { swipeLeft() }
        compose.waitForIdle()
    }

    private fun emptySession(): WidgetHostSession {
        val manager = FakeWidgetManagerGateway()
        val gateway = object : WidgetHostGateway {
            override val providerChanges = MutableStateFlow(0)
            override fun startListening() = Unit
            override fun stopListening() = Unit
            override fun allocateAppWidgetId(): Int = 1
            override fun deleteAppWidgetId(appWidgetId: Int) = Unit
            override fun getAppWidgetIds(): Set<Int> = setOf(1, 2, 3)
            override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView =
                DastAppWidgetHostView(ApplicationProvider.getApplicationContext<Context>())

            override fun startConfigureActivity(
                activity: Activity,
                appWidgetId: Int,
                requestCode: Int,
                options: Bundle?,
            ) = Unit
        }
        return WidgetHostSession(
            host = gateway,
            manager = manager,
            lifecycle = WidgetHostLifecycle(gateway),
            sweeper = WidgetOrphanSweeper(gateway),
            lookup = WidgetProviderLookup(manager, FakeWidgetProfiles()),
        )
    }

    private companion object {
        const val STACK_TAG = "stack"
    }
}
