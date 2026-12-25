package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.LocalWidgetColumnPadding
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineSlotActions
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetSlot
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetsSlot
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
class HomeInlineWidgetSlotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val providerChanges = MutableStateFlow(0)

    @Test
    fun `natural height comes from provider targetCellHeight when placement height is unset`() {
        val manager = FakeWidgetManagerGateway()
        val info = providerInfo(minResizeHeight = 64).apply {
            targetCellHeight = 2
            minHeight = 40
        }
        manager.infos[7] = info
        val hostView = DastAppWidgetHostView(context)
        val reported = mutableListOf<Pair<Float, Float>>()
        hostView.sizeReporter = { _, w, h -> reported += w to h }
        val session = sessionFor(hostView, manager)
        var favouritesTopPx = 0f

        compose.setContent {
            DastLauncherTheme {
                Column(Modifier.width(360.dp)) {
                    HomeInlineWidgetSlot(
                        placement = placement(appWidgetId = 7).copy(heightDp = 0, fullWidth = false),
                        session = session,
                        slot = WidgetSlotState(),
                        onOptions = {},
                        onReplace = {},
                        onRemove = {},
                        windowHeightDp = 720,
                    )
                    Text(
                        text = "Favourite",
                        modifier = Modifier.onGloballyPositioned { favouritesTopPx = it.boundsInRoot().top },
                    )
                }
            }
        }
        compose.waitForIdle()

        assertEquals(144, hostView.height)
        assertTrue(favouritesTopPx >= 160f)
        assertEquals(328f to 144f, reported.last())
    }

    @Test
    fun `a widget stays clear of the rail until it is set to full width`() {
        val manager = FakeWidgetManagerGateway().apply { infos[7] = providerInfo() }
        val hostView = DastAppWidgetHostView(context)
        val session = sessionFor(hostView, manager)
        val slot = WidgetSlotState()
        var fullWidth by mutableStateOf(false)
        hostView.setPadding(8, 0, 8, 0)
        compose.setContent {
            DastLauncherTheme {
                CompositionLocalProvider(LocalWidgetColumnPadding provides PaddingValues(start = 24.dp, end = 48.dp)) {
                    HomeInlineWidgetSlot(
                        placement = placement(appWidgetId = 7).copy(heightDp = 120, fullWidth = fullWidth),
                        session = session,
                        slot = slot,
                        onOptions = {},
                        onReplace = {},
                        onRemove = {},
                        windowHeightDp = 720,
                    )
                }
            }
        }
        compose.waitForIdle()
        assertEquals("the visible part ends at the margins", 288, hostView.width - 16)

        fullWidth = true
        compose.waitForIdle()
        assertEquals("the visible part reaches both edges", 360, hostView.width - 16)
        val onScreen = IntArray(2).also(hostView::getLocationInWindow)
        assertEquals("the system's own padding stays outside the window", -8, onScreen.first())
    }

    @Test
    fun `full width removes horizontal padding and reports full screen width`() {
        val manager = FakeWidgetManagerGateway()
        val info = providerInfo()
        manager.infos[7] = info
        val hostView = DastAppWidgetHostView(context)
        val reported = mutableListOf<Pair<Float, Float>>()
        hostView.sizeReporter = { _, w, h -> reported += w to h }
        val session = sessionFor(hostView, manager)

        compose.setContent {
            DastLauncherTheme {
                Box(Modifier.width(360.dp)) {
                    HomeInlineWidgetSlot(
                        placement = placement(appWidgetId = 7).copy(heightDp = 120, fullWidth = true),
                        session = session,
                        slot = WidgetSlotState(),
                        onOptions = {},
                        onReplace = {},
                        onRemove = {},
                        windowHeightDp = 720,
                    )
                }
            }
        }
        compose.waitForIdle()

        assertEquals(360, hostView.width)
        assertEquals(360f to 120f, reported.last())
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h720dp-mdpi", fontScale = 2.0f)
    fun `wrapping widget content at 200 percent font scale expands without fixed height clipping`() {
        val manager = FakeWidgetManagerGateway()
        val info = providerInfo().apply { minHeight = 64 }
        manager.infos[7] = info
        val hostView = DastAppWidgetHostView(context)
        val textView = TextView(context).apply {
            text = """
                Line one
                Line two
                Line three
                Line four
                Line five
            """.trimIndent()
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
        hostView.addView(textView)
        val session = sessionFor(hostView, manager)

        compose.setContent {
            val baseDensity = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(baseDensity, fontScale = 2f)) {
                DastLauncherTheme {
                    Box(Modifier.fillMaxWidth().testTag("slot")) {
                        HomeInlineWidgetSlot(
                            placement = placement(appWidgetId = 7).copy(heightDp = 64),
                            session = session,
                            slot = WidgetSlotState(),
                            onOptions = {},
                            onReplace = {},
                            onRemove = {},
                            windowHeightDp = 720,
                        )
                    }
                }
            }
        }
        compose.waitForIdle()

        val nodeHeightPx = compose.onNodeWithTag("slot").fetchSemanticsNode().size.height
        val minExpectedPx = with(compose.density) { 64.dp.roundToPx() }
        assertTrue(
            "Expected widget to expand past 64dp for 200% font scale, got ${hostView.height}",
            hostView.height > minExpectedPx,
        )
        assertTrue(
            "Expected Compose slot ($nodeHeightPx) to fit hostView (${hostView.height})",
            nodeHeightPx >= hostView.height,
        )
    }

    @Test
    fun `talkback can replace the clock fill the screen add and remove without a gesture`() {
        val manager = FakeWidgetManagerGateway()
        manager.infos[7] = providerInfo()
        val hostView = DastAppWidgetHostView(context)
        val calls = mutableListOf<String>()
        compose.setContent {
            DastLauncherTheme {
                Box(Modifier.fillMaxWidth()) {
                    HomeInlineWidgetsSlot(
                        placements = listOf(placement(appWidgetId = 7)),
                        session = sessionFor(hostView, manager),
                        slot = WidgetSlotState(),
                        actions = HomeInlineSlotActions(
                            onOptions = { calls += "options" },
                            onReplace = {},
                            onRemove = { calls += "remove" },
                            onReplaceClock = { _, on -> calls += "clock:$on" },
                            onFillScreen = { _, enabled -> calls += "fill:$enabled" },
                            onAddAnother = { calls += "add" },
                        ),
                        windowHeightDp = 720,
                    )
                }
            }
        }
        compose.waitForIdle()

        val actions = compose.onNodeWithContentDescription("Example").fetchSemanticsNode()
            .config[SemanticsActions.CustomActions]
        listOf("Replace clock", "Fill screen", "Add another widget", "Remove", "Widget options").forEach { label ->
            assertTrue(actions.any { it.label == label })
        }
        actions.first { it.label == "Replace clock" }.action()
        actions.first { it.label == "Fill screen" }.action()
        actions.first { it.label == "Add another widget" }.action()
        actions.first { it.label == "Remove" }.action()

        assertEquals(listOf("clock:true", "fill:true", "add", "remove"), calls)
    }

    @Test
    fun `a widget whose app was uninstalled turns into the unavailable card at once`() {
        val manager = FakeWidgetManagerGateway()
        manager.infos[7] = providerInfo(minResizeHeight = 64)
        val session = sessionFor(DastAppWidgetHostView(context), manager)
        compose.setContent {
            DastLauncherTheme {
                HomeInlineWidgetSlot(
                    placement = placement(appWidgetId = 7).copy(heightDp = 120),
                    session = session,
                    slot = WidgetSlotState(),
                    onOptions = {},
                    onReplace = {},
                    onRemove = {},
                    windowHeightDp = 720,
                )
            }
        }
        compose.onNodeWithText(context.getString(R.string.widgets_unavailable)).assertDoesNotExist()

        manager.infos.clear()
        providerChanges.value++

        compose.onNodeWithText(context.getString(R.string.widgets_unavailable)).assertExists()
    }

    private fun sessionFor(view: AppWidgetHostView, manager: FakeWidgetManagerGateway): WidgetHostSession {
        val gateway = object : WidgetHostGateway {
            override val providerChanges = this@HomeInlineWidgetSlotTest.providerChanges
            override fun startListening() = Unit
            override fun stopListening() = Unit
            override fun allocateAppWidgetId(): Int = 7
            override fun deleteAppWidgetId(appWidgetId: Int) = Unit
            override fun getAppWidgetIds(): Set<Int> = setOf(7)
            override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView = view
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
}
