package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class AppSheetBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun openAndCloseAppSheet() = benchmarkRule.measureRepeated(
        packageName = TargetApp.PACKAGE,
        metrics = frameMetrics(),
        iterations = TargetApp.ITERATIONS,
        setupBlock = {
            killProcess()
            showHome()
            openAppListSection()
        },
    ) {
        openAppSheet()
        closeAppSheet()
    }
}
