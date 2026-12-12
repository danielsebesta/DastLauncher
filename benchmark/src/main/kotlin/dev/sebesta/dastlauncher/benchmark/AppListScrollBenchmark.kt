package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Scrolling the app list, which is the list the launcher shows all day. */
@LargeTest
@RunWith(AndroidJUnit4::class)
class AppListScrollBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollOfAppList() = benchmarkRule.measureRepeated(
        packageName = TargetApp.PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        iterations = TargetApp.ITERATIONS,
        startupMode = StartupMode.WARM,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        openAppListSection()
        scrollAppList()
    }
}
