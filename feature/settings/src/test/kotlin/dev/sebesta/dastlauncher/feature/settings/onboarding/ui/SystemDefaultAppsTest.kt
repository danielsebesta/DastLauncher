package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class SystemDefaultAppsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val packages = shadowOf(context.packageManager)
    private val apps = SystemDefaultApps(context, UnconfinedTestDispatcher())

    @Test
    fun aBrowserIsWhateverOpensAnyWebLink() = runTest {
        install("org.example.fox", system = false, webLinks())

        assertEquals(listOf("org.example.fox"), apps.forEssentials()[BROWSER].map { it.packageName })
    }

    @Test
    fun anAppThatOnlyClaimsItsOwnSiteIsNoBrowser() = runTest {
        install("org.example.shop", system = false, webLinks().apply { addDataAuthority("shop.example", null) })

        assertTrue(apps.forEssentials()[BROWSER].isEmpty())
    }

    @Test
    fun theCameraOfThePhoneComesBeforeAnInstalledOne() = runTest {
        install("org.example.filters", system = false, filterFor(MediaStore.ACTION_IMAGE_CAPTURE))
        install("com.motorola.camera", system = true, filterFor(MediaStore.ACTION_IMAGE_CAPTURE))

        packages.setShouldShowActivityChooser(true)

        val cameras = apps.forEssentials()[CAMERA].map { it.packageName }

        assertEquals(listOf("com.motorola.camera", "org.example.filters"), cameras.filter { it != "android" })
    }

    @Test
    fun theCameraOfThePhoneWinsEvenWhenItOnlyTakesStillImages() = runTest {
        install("org.example.filters", system = false, filterFor(MediaStore.ACTION_IMAGE_CAPTURE))
        install("com.motorola.camera", system = true, filterFor(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))

        assertEquals("com.motorola.camera", apps.forEssentials()[CAMERA].first().packageName)
    }

    @Test
    fun aPhoneWithoutAnyOfThemSuggestsNothing() = runTest {
        assertEquals(ESSENTIALS, apps.forEssentials().size)
        assertTrue(apps.forEssentials()[CAMERA].isEmpty())
    }

    private fun webLinks() = filterFor(Intent.ACTION_VIEW).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
        addDataScheme("http")
        addDataScheme("https")
    }

    private fun filterFor(action: String) = IntentFilter(action).apply { addCategory(Intent.CATEGORY_DEFAULT) }

    private fun install(name: String, system: Boolean, filter: IntentFilter) {
        val activity = ComponentName(name, "$name.Main")
        packages.addActivityIfNotPresent(activity)
        if (system) {
            packages.getInternalMutablePackageInfo(name).applicationInfo?.let {
                it.flags =
                    it.flags or ApplicationInfo.FLAG_SYSTEM
            }
        }
        packages.addIntentFilterForActivity(activity, filter)
    }

    private companion object {
        const val CAMERA = 2
        const val BROWSER = 3
        const val ESSENTIALS = 4
    }
}
