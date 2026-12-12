package dev.sebesta.dastlauncher.data.apps

/** Wall-clock time in milliseconds, comparable with the system's install times. */
internal fun interface WallClock {
    fun now(): Long
}
