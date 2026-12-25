package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun startup() {
        prepareCompletedHome()
        baselineProfileRule.collect(
            packageName = TargetApp.PACKAGE,
            includeInStartupProfile = true,
        ) {
            becomeHomeApp()
            showHome()
            await(TargetApp.RAIL)
        }
    }

    @Test
    fun homeUse() = baselineProfileRule.collect(packageName = TargetApp.PACKAGE) {
        becomeHomeApp()
        showHome()
        finishSetupIfShown()
        openSearch(TargetApp.TYPED_SEARCH_TEXT)
        deleteSearchText()
        closeSearch()
        openSearch(TargetApp.CALCULATION_TEXT)
        closeSearch()
        openAppListSection()
        scrollAppList()
        scrubRail()
        openAppSheet()
        closeAppSheet()
        openRowPopup()
        closeRowPopup()
        launchAppFromList()
    }

    @Test
    fun settingsUse() = baselineProfileRule.collect(packageName = TargetApp.PACKAGE) {
        becomeHomeApp()
        showHome()
        finishSetupIfShown()
        showSettings()
        openAppearanceSettings()
        openHomeSettings()
    }

    @Test
    fun mediaUse() {
        TestPlayer().use {
            baselineProfileRule.collect(packageName = TargetApp.PACKAGE) {
                becomeHomeApp()
                showHome()
                finishSetupIfShown()
                awaitMediaCard()
                skipTracks()
            }
        }
    }
}
