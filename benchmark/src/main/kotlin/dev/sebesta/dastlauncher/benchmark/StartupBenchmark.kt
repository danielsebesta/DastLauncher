package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Cold start of the home activity, which is where the plan's startup budget comes from. */
@LargeTest
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun coldStartOfHome() = benchmarkRule.measureRepeated(
        packageName = TargetApp.PACKAGE,
        metrics = listOf(StartupTimingMetric()),
        iterations = TargetApp.ITERATIONS,
        startupMode = StartupMode.COLD,
    ) {
        // The launcher icon in another launcher opens HomeActivity through LauncherEntryPoint.
        startActivityAndWait()
    }
}
