package dev.sebesta.dastlauncher.feature.home.ui

import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.ProvideAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.theme.MonochromeLook
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import dev.sebesta.dastlauncher.core.model.NotificationPictureKind
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.core.testing.awaitFirstFrame
import dev.sebesta.dastlauncher.core.testing.captureRoboImageWhenSettled
import dev.sebesta.dastlauncher.core.testing.screenshotOptions
import dev.sebesta.dastlauncher.core.ui.notifications.LocalNotificationPictureLoader
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.notifications.AppNotifications
import dev.sebesta.dastlauncher.data.notifications.NotificationAppKey
import dev.sebesta.dastlauncher.data.notifications.RowNotificationPreview
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeFolderMember
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.RowNotifications
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "cs-w360dp-h1200dp-xhdpi")
internal class AppRowPreviewScreenshotTest(private val variant: ScreenshotVariant) {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun matchesGolden() = capture("Previews", variant) {
        val scope = rememberCoroutineScope()
        val environment = remember(scope) {
            previewEnvironment(scope, ThumbSide.Right).copy(notifications = mutableStateOf(notifications()))
        }
        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current, dispatcher = Dispatchers.Unconfined)) {
            Column(
                modifier = Modifier.padding(vertical = Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
            ) {
                APPS.forEach { app ->
                    AppRow(app = app, layer = RowLayer.Favourites, environment = environment, alpha = { 1f })
                }
            }
        }
    }

    @Test
    fun aFolderShowsItsNewestMessage() = capture("FolderPreview", variant) {
        val scope = rememberCoroutineScope()
        val environment = remember(scope) {
            previewEnvironment(scope, ThumbSide.Right).copy(notifications = mutableStateOf(notifications()))
        }
        val folder = HomeFavourite.Folder(1, "Zprávy", APPS.take(FOLDER_SIZE).map(HomeFolderMember::App))
        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current, dispatcher = Dispatchers.Unconfined)) {
            FolderRow(folder = folder, environment = environment, alpha = { 1f })
        }
    }

    @Test
    fun quickActionsShowTheirApp() = capture("QuickActions", variant) { QuickActions() }

    @Test
    fun quickActionsHaveNoPlatesInMonochrome() = capture("QuickActionsMonochrome", variant) {
        MonochromeLook(enabled = true) { QuickActions(themed = true) }
    }

    @Composable
    private fun QuickActions(themed: Boolean = false) {
        val scope = rememberCoroutineScope()
        val environment = remember(scope) {
            previewEnvironment(scope, ThumbSide.Right).copy(loadShortcutIcon = { _, sizePx ->
                basket(sizePx).copy(themed = themed)
            })
        }
        val folder = HomeFavourite.Folder(1, "Nákupy", QUICK_ACTIONS.map(HomeFolderMember::Shortcut))
        ProvideAppIconLoader(PreviewAppIconLoader(LocalContext.current, dispatcher = Dispatchers.Unconfined)) {
            Column(modifier = Modifier.padding(vertical = Spacing.Large)) {
                QUICK_ACTIONS.forEach { shortcut ->
                    ShortcutRow(
                        shortcut = shortcut,
                        layer = RowLayer.Favourites,
                        environment = environment,
                        alpha = { 1f },
                    )
                }
                FolderRow(folder = folder, environment = environment, alpha = { 1f })
            }
        }
    }

    private fun basket(sizePx: Int): ShortcutRowIcon {
        val bitmap = PortraitLoader.cached(
            NotificationPicture("basket", NotificationPictureKind.Image, 1),
            sizePx,
        ).asAndroidBitmap()
        return ShortcutRowIcon(bitmap = bitmap, needsPlate = false, themed = false, maskable = true)
    }

    private fun notifications() = RowNotifications(
        APPS.zip(PREVIEWS).associate { (app, preview) ->
            val key = NotificationAppKey(app.id.packageName, app.id.profileSerial)
            key to AppNotifications(key = key, count = 2, exceedsCap = false, preview = preview)
        },
    )

    private fun capture(name: String, variant: ScreenshotVariant, content: @Composable () -> Unit) {
        var hostView: View? = null
        composeRule.setContent {
            val hostComposeView = LocalView.current
            SideEffect { hostView = hostComposeView }
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale = variant.fontScale),
                LocalLayoutDirection provides variant.layoutDirection,
                LocalNotificationPictureLoader provides PortraitLoader,
            ) {
                DastLauncherTheme(
                    darkTheme = variant.darkTheme,
                    colorSource = ColorSource.Seed(DefaultSeedColor),
                    wallpaper = WallpaperHint.NoColors,
                    reducedMotion = true,
                ) {
                    ProvideAppIconShape(AppIconShape.Circle) {
                        Box(
                            Modifier.testTag(TAG).fillMaxWidth().background(Color(0xFF3B5368)),
                        ) { content() }
                    }
                }
            }
        }
        awaitFirstFrame(
            waitForIdle = composeRule::waitForIdle,
            capture = { composeRule.onNodeWithTag(TAG).captureToImage().asAndroidBitmap() },
            redraw = { composeRule.runOnUiThread { hostView?.rootView?.invalidate() } },
        )
        composeRule.onNodeWithTag(TAG).captureRoboImageWhenSettled(
            filePath = "src/test/screenshots/AppRow_${name}_${variant.name}.png",
            roborazziOptions = screenshotOptions(),
            waitForIdle = composeRule::waitForIdle,
        )
    }

    companion object {
        private const val TAG = "rows"
        private const val FOLDER_SIZE = 4

        private val APPS = listOf("Messenger", "Gmail", "WhatsApp", "Instagram", "Kalendář", "Pinterest").map {
            PreviewData.entry(it, it.take(1))
        }

        private val QUICK_ACTIONS = listOf(
            quickAction("Košík", ProfileKind.Personal),
            quickAction("Mastodon", ProfileKind.Personal).copy(isWebApp = true),
            quickAction("Nový úkol", ProfileKind.Work),
        )

        private fun quickAction(label: String, profile: ProfileKind) = PreviewData.previewShortcut.copy(
            key = ShortcutKey("preview.browser", label, StoredProfileKind.Personal),
            label = label,
            profileKind = profile,
            isWebApp = false,
        )

        private val PREVIEWS = listOf(
            preview("Alice Nováková", "V sedm u kina, lístky mám. Vezmi bundu, bude zima.", identity = 0),
            preview("Jana Dvořáková", "Podklady na pondělí", identity = 1),
            preview("Rodina", "Mamka: A mléko taky", identity = null),
            preview("Tomáš", "Uvidíme se zítra", identity = 2, own = true),
            preview("Porada", "", identity = null),
            preview("", "alice a 99 dalších: To se mi líbí", identity = 1),
        )

        private fun preview(title: String, text: String, identity: Long?, own: Boolean = false) =
            RowNotificationPreview(
                key = title + text,
                text = text,
                postedAtMillis = 0,
                title = title,
                own = own,
                avatar = identity?.let { NotificationPicture(title + text, NotificationPictureKind.Sender, it) },
            )

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun parameters(): List<Array<Any>> = listOf(
            ScreenshotVariant.Light,
            ScreenshotVariant.Dark,
            ScreenshotVariant.FontScale200,
            ScreenshotVariant.Rtl,
        ).map { variant -> arrayOf(variant) }
    }
}
