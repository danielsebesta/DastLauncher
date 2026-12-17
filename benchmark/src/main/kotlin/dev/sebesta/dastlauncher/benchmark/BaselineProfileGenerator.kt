package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Walks the journeys the launcher runs most often, so ART compiles them ahead of time. `./gradlew
 * :app:generateReleaseBaselineProfile` runs it on a rooted device, an emulator or a Gradle-managed device and writes
 * the profile into `app/src/release/generated/baselineProfiles`.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun homeUse() = baselineProfileRule.collect(
        packageName = TargetApp.PACKAGE,
        includeInStartupProfile = true,
    ) {
        startActivityAndWait()
        finishOnboardingIfShown()
        openAppListSection()
        scrollAppList()
        scrubRail()
    }
}
