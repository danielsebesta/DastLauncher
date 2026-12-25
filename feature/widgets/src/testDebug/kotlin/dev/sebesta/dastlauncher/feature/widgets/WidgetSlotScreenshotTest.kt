package dev.sebesta.dastlauncher.feature.widgets

import android.app.Activity
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.UserHandle
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureNodeImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.core.ui.WidgetSlotState
import dev.sebesta.dastlauncher.data.widgets.WidgetProfileKind
import dev.sebesta.dastlauncher.data.widgets.WidgetProviderIdentity
import dev.sebesta.dastlauncher.data.widgets.WidgetSurface
import dev.sebesta.dastlauncher.feature.widgets.bind.WidgetManagerGateway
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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
internal class WidgetSlotScreenshotTest(
    private val scene: SlotScene,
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
            val context = LocalContext.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
            ) {
                DastLauncherTheme(darkTheme = variant.darkTheme) {
                    val cardBg = MaterialTheme.colorScheme.surfaceContainerHigh.toArgb()
                    val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
                    val subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
                    val session = fakeSession(
                        context = context,
                        cardBgArgb = cardBg,
                        titleColorArgb = titleColor,
                        subtitleColorArgb = subtitleColor,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        modifier = Modifier.fillMaxWidth().testTag(SCREEN_TAG),
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            HomeInlineWidgetsSlot(
                                placements = listOf(samplePlacement(fullWidth = scene.fullWidth)),
                                session = session,
                                slot = WidgetSlotState(),
                                actions = HomeInlineSlotActions(
                                    onOptions = {},
                                    onReplace = {},
                                    onRemove = {},
                                ),
                                windowHeightDp = WINDOW_HEIGHT_DP,
                            )
                            Text(
                                text = "Favourites",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
                            )
                        }
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(SCREEN_TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(SCREEN_TAG)
            .captureNodeImageWhenSettled(waitForIdle = composeRule::waitForIdle)
            .captureRoboImage(
                filePath = "src/test/screenshots/WidgetSlot${scene.name}_${variant.name}.png",
                roborazziOptions = screenshotOptions(),
            )
    }

    private fun fakeSession(
        context: Context,
        cardBgArgb: Int,
        titleColorArgb: Int,
        subtitleColorArgb: Int,
    ): WidgetHostSession {
        val info = AppWidgetProviderInfo().apply {
            provider = ComponentName("dev.example", "dev.example.Weather")
            minHeight = 96
        }
        val manager = object : WidgetManagerGateway {
            override fun getInstalledProvidersForProfile(profile: UserHandle) = listOf(info)
            override fun getAppWidgetInfo(appWidgetId: Int) = info
            override fun bindAppWidgetIdIfAllowed(
                appWidgetId: Int,
                profile: UserHandle,
                provider: ComponentName,
                options: Bundle?,
            ) = true
        }
        val gateway = object : WidgetHostGateway {
            override val providerChanges = MutableStateFlow(0)
            override fun startListening() = Unit
            override fun stopListening() = Unit
            override fun allocateAppWidgetId(): Int = 1
            override fun deleteAppWidgetId(appWidgetId: Int) = Unit
            override fun getAppWidgetIds(): Set<Int> = setOf(1)
            override fun createView(appWidgetId: Int, info: AppWidgetProviderInfo): AppWidgetHostView =
                sampleHostView(context, cardBgArgb, titleColorArgb, subtitleColorArgb)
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

    private fun sampleHostView(
        context: Context,
        cardBgArgb: Int,
        titleColorArgb: Int,
        subtitleColorArgb: Int,
    ): DastAppWidgetHostView {
        val density = context.resources.displayMetrics.density
        val padPx = (16 * density).toInt()
        val isRtl = variant.layoutDirection == LayoutDirection.Rtl
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (isRtl) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
            setPadding(padPx, padPx, padPx, padPx)
            background = GradientDrawable().apply {
                setColor(cardBgArgb)
                cornerRadius = 16 * density
            }
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
            addView(
                TextView(context).apply {
                    text = "Prague 18°"
                    setTextColor(titleColorArgb)
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, 20f * density * variant.fontScale)
                },
            )
            addView(
                TextView(context).apply {
                    text = "Partly cloudy · Feels like 17°"
                    setTextColor(subtitleColorArgb)
                    setTextSize(TypedValue.COMPLEX_UNIT_PX, 14f * density * variant.fontScale)
                },
            )
        }
        return DastAppWidgetHostView(context).apply {
            sizeReporter = { _, _, _ -> }
            addView(container)
        }
    }

    private fun samplePlacement(fullWidth: Boolean) = WidgetPlacement(
        uuid = "slot-sample",
        appWidgetId = 1,
        provider = WidgetProviderIdentity("dev.example", "dev.example.Weather"),
        profileKind = WidgetProfileKind.Personal,
        profileSerial = 0L,
        surface = WidgetSurface.HomeInline,
        heightDp = 96,
        savedLabel = "Weather",
        isPendingConfig = false,
        fullWidth = fullWidth,
    )

    internal enum class SlotScene(val fullWidth: Boolean) {
        FullWidth(fullWidth = true),
        Inset(fullWidth = false),
    }

    private companion object {
        const val SCREEN_TAG = "screen"
        const val WINDOW_HEIGHT_DP = 720

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun parameters(): List<Array<Any>> = SlotScene.entries.flatMap { scene ->
            listOf(
                ScreenshotVariant.Light,
                ScreenshotVariant.Dark,
                ScreenshotVariant.FontScale200,
                ScreenshotVariant.Rtl,
            ).map { variant -> arrayOf(scene, variant) }
        }
    }
}
