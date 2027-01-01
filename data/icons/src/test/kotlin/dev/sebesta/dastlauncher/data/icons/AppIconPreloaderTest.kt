package dev.sebesta.dastlauncher.data.icons

import android.app.Application
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.test.core.app.ApplicationProvider
import coil3.request.ImageRequest
import coil3.size.Size
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntryId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppIconPreloaderTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val personal = AppEntryId("com.example.mail", "com.example.mail.Main", profileSerial = 0)
    private val work = personal.copy(profileSerial = 10)
    private val privateApp = personal.copy(profileSerial = 11)

    @Test
    fun `prefetch populates disk and memory caches and skips private profile`() = runTest {
        val dir = tempFolder.newFolder("icons-prefetch")
        val platform = FakeIconPlatform(defaultSizePx = 48, memoryClassMb = 16).apply {
            icons[personal] = { ColorDrawable(Color.RED) }
            icons[work] = { ColorDrawable(Color.BLUE) }
            icons[privateApp] = { ColorDrawable(Color.GREEN) }
        }
        val guard = PrivateProfileGuard(platform)
        val diskCache = IconDiskCache(dir, isPrivateProfile = guard::isPrivate)
        val packSource = IconPackSource(FakeIconPackPlatform(), Dispatchers.Unconfined, unwritableFilterCache())
        val pipeline = IconPipeline(
            platform = platform,
            packSource = packSource,
            diskCache = diskCache,
            privateProfileGuard = guard,
        )
        val loader = PlatformAppIconLoader(
            context = context,
            pipeline = pipeline,
            imageLoader = createIconImageLoader(context, pipeline, platform, Dispatchers.Unconfined, diskCache),
            dispatcher = Dispatchers.Unconfined,
            packSource = packSource,
            packPlatform = FakeIconPackPlatform(),
            hostConfiguration = IconHostConfiguration(context),
            wallpaperAccentStamp = WallpaperAccentStamp(context),
            settingsStore = FakeLauncherSettingsStore(),
            iconChoices = FakePerAppIconChoiceRepository(),
            settingsRepository = FakeSettingsRepository(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
            prefetchDispatcher = Dispatchers.Unconfined,
        )
        loader.setPrivateProfileSerial(11L)

        loader.prefetch(listOf(personal, work, privateApp), sizePx = 48)

        assertTrue(diskCache.totalSizeBytes() > 0L)
        assertNotNull(loader.cachedKindOf(personal, IconStyle.Monochrome))
        assertNotNull(
            "The bitmap and kind are both available synchronously before composition draws",
            loader.cachedBitmap(
                personal,
                sizePx = 48,
                shape = AppIconShape.System,
                style = IconStyle.Monochrome,
                palette = dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette.Untinted,
            ),
        )
        assertNotNull(loader.cachedKindOf(work, IconStyle.Monochrome))
        assertNull(loader.cachedKindOf(privateApp, IconStyle.Monochrome))

        platform.loads.clear()
        val requestPersonal = ImageRequest.Builder(context)
            .data(personal)
            .size(Size(48, 48))
            .iconMask(IconMask.System)
            .iconStyle(IconStyle.Monochrome)
            .appIconShape(AppIconShape.System)
            .memoryCacheKeyExtra(REVISION_KEY, loader.revision.value.toString())
            .build()
        loader.imageLoader.execute(requestPersonal)
        assertEquals(emptyList<AppEntryId>(), platform.loads)
    }
}
