package dev.sebesta.dastlauncher.feature.home

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import coil3.ImageLoader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.data.icons.AppIconKind
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.AppIconPreloader
import dev.sebesta.dastlauncher.data.icons.IconStyle
import dev.sebesta.dastlauncher.data.icons.ProvideAppIconLoader
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.data.toHomeSections
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h720dp-xhdpi")
class HomeIconPrefetchTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun readyHomeRequestsPrefetchForVisibleRowsAndFirstIconsPerRailLetter() {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val requestedIds = mutableListOf<AppEntryId>()
        val requestedSizes = mutableListOf<Int>()
        val fakeLoader = object : AppIconLoader {
            override val imageLoader: ImageLoader = ImageLoader.Builder(context).build()
            override val revision: StateFlow<Int> = MutableStateFlow(0)
            override val privateProfileSerial: StateFlow<Long?> = MutableStateFlow(null)
            override val themedIcons: StateFlow<Boolean> = MutableStateFlow(false)

            override val preloader: AppIconPreloader = object : AppIconPreloader {
                override suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int) = Unit

                override fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int) {
                    requestedIds += ids
                    requestedSizes += sizePx
                }
            }

            override fun setPrivateProfileSerial(serial: Long?) = Unit

            override suspend fun kindOf(id: AppEntryId, style: IconStyle): AppIconKind? = null

            override suspend fun profileBadge(profileSerial: Long): Bitmap? = null

            override fun invalidatePackage(packageName: String) = Unit

            override fun invalidateProfile(profileSerial: Long) = Unit
        }

        val longSectionA = AppSection(
            label = "A",
            entries = List(6) { index -> PreviewData.entry("App$index", "A") },
        )
        val sectionB = AppSection(
            label = "B",
            entries = listOf(PreviewData.entry("Beta", "B")),
        )
        val state = HomeUiState.Ready(
            favouriteItems = PreviewData.favouriteItems,
            sections = listOf(longSectionA, sectionB).toHomeSections(),
        )

        compose.setContent {
            DastLauncherTheme {
                ProvideAppIconLoader(fakeLoader) {
                    HomeScreen(state = state, onEvent = {})
                }
            }
        }
        compose.waitForIdle()

        assertTrue(requestedSizes.any { it > 0 })
        PreviewData.favouriteItems.filterIsInstance<HomeFavourite.App>().forEach { fav ->
            assertTrue(fav.entry.id in requestedIds)
        }
        // First 4 icons of section A and section B's icon are prefetched; the 6th entry in section A is not.
        longSectionA.entries.take(4).forEach { entry ->
            assertTrue(entry.id in requestedIds)
        }
        assertTrue(sectionB.entries.first().id in requestedIds)
        assertTrue(longSectionA.entries[5].id !in requestedIds)
    }
}
