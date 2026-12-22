package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class MediaCardBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    private lateinit var player: TestPlayer

    @Before
    fun startPlayer() {
        player = TestPlayer()
    }

    @After
    fun stopPlayer() = player.close()

    @Test
    fun skipTracks() = benchmarkRule.measureRepeated(
        packageName = TargetApp.PACKAGE,
        metrics = frameMetrics(),
        iterations = TargetApp.ITERATIONS,
        setupBlock = {
            killProcess()
            showHome()
            awaitMediaCard()
        },
    ) {
        skipTracks()
    }
}
