package dev.sebesta.dastlauncher.benchmark

import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingGfxInfoMetric
import androidx.benchmark.macro.Metric

@OptIn(ExperimentalMetricApi::class)
internal fun frameMetrics(): List<Metric> = listOf(FrameTimingGfxInfoMetric())
