package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetProviderLookup
import dev.sebesta.dastlauncher.feature.widgets.data.WidgetPlacement
import dev.sebesta.dastlauncher.feature.widgets.host.DastAppWidgetHostView
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostGateway
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostLifecycle
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetHostSession
import dev.sebesta.dastlauncher.feature.widgets.host.WidgetOrphanSweeper
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineSlotActions
import dev.sebesta.dastlauncher.feature.widgets.ui.HomeInlineWidgetsSlot
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h720dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WidgetRecoverySlotTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val providerChanges = MutableStateFlow(0)
    private val manager = FakeWidgetManagerGateway()

    @Test
    fun `a restored widget shows the set up card at its saved height and asks for set up`() {
        manager.offer(providerInfo())
        val setUps = mutableListOf<String>()
        show(placement(appWidgetId = null).copy(heightDp = SAVED_HEIGHT_DP), onSetUp = { setUps += it })

        compose.onNode(hasText("Example") and hasText(text(R.string.widgets_not_set_up))).assertExists()
        compose.onNodeWithTag(SLOT_TAG).assertHeightIsEqualTo((SAVED_HEIGHT_DP + SLOT_PADDING_DP).dp)
        compose.onNodeWithText(text(R.string.widgets_set_up)).assertHasClickAction().performClick()

        assertEquals(listOf("uuid"), setUps)
    }

    @Test
    fun `installing the missing app turns the card into set up`() {
        show(placement(appWidgetId = null))
        compose.onNodeWithText(text(R.string.widgets_app_not_installed)).assertExists()
        compose.onNodeWithText(text(R.string.widgets_set_up)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.widgets_action_remove)).assertHasClickAction()

        manager.offer(providerInfo())
        providerChanges.value++

        compose.onNodeWithText(text(R.string.widgets_not_set_up)).assertExists()
        compose.onNodeWithText(text(R.string.widgets_set_up)).assertHasClickAction()
    }

    @Test
    fun `a widget whose app comes back offers set up instead of replace`() {
        show(placement(appWidgetId = 7))
        compose.onNodeWithText(text(R.string.widgets_unavailable)).assertExists()
        compose.onNodeWithText(text(R.string.widgets_unavailable_replace)).assertHasClickAction()

        manager.offer(providerInfo())
        providerChanges.value++

        compose.onNodeWithText(text(R.string.widgets_unavailable)).assertDoesNotExist()
        compose.onNodeWithText(text(R.string.widgets_set_up)).assertHasClickAction()
    }

    private fun show(placement: WidgetPlacement, onSetUp: (String) -> Unit = {}) {
        val session = sessionFor(DastAppWidgetHostView(context))
        compose.setContent {
            DastLauncherTheme {
                Box(Modifier.testTag(SLOT_TAG)) {
                    HomeInlineWidgetsSlot(
                        placements = listOf(placement),
                        session = session,
                        slot = WidgetSlotState(),
                        actions = HomeInlineSlotActions(
                            onOptions = {},
                            onReplace = {},
                            onRemove = {},
                            onSetUp = onSetUp,
                        ),
                        windowHeightDp = WINDOW_HEIGHT_DP,
                    )
                }
            }
        }
    }

    private fun text(id: Int) = context.getString(id)

    private fun sessionFor(view: AppWidgetHostView): WidgetHostSession {
        val gateway = object : WidgetHostGateway {
            override val providerChanges = this@WidgetRecoverySlotTest.providerChanges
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

    private companion object {
        const val SLOT_TAG = "slot"
        const val SAVED_HEIGHT_DP = 160
        const val SLOT_PADDING_DP = 16
        const val WINDOW_HEIGHT_DP = 720
    }
}
