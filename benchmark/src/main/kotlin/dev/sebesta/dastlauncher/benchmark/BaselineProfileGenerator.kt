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
    fun startup() = baselineProfileRule.collect(
        packageName = TargetApp.PACKAGE,
        includeInStartupProfile = true,
    ) {
        becomeHomeApp()
        showHome()
        finishOnboardingIfShown()
    }

    @Test
    fun homeUse() = baselineProfileRule.collect(packageName = TargetApp.PACKAGE) {
        becomeHomeApp()
        showHome()
        finishOnboardingIfShown()
        openSearch()
        closeSearch()
        openAppListSection()
        scrollAppList()
        scrubRail()
        openAppSheet()
        closeAppSheet()
    }

    @Test
    fun mediaUse() {
        TestPlayer().use {
            baselineProfileRule.collect(packageName = TargetApp.PACKAGE) {
                becomeHomeApp()
                showHome()
                finishOnboardingIfShown()
                awaitMediaCard()
                skipTracks()
            }
        }
    }
}
