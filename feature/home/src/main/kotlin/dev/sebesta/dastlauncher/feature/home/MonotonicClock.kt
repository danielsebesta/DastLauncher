package dev.sebesta.dastlauncher.feature.home

private const val NANOS_PER_MS = 1_000_000L

internal fun monotonicMs(): Long = System.nanoTime() / NANOS_PER_MS
