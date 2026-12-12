package dev.sebesta.dastlauncher.feature.home.arbiter

/** What lies under a finger when it lands (home and rail spec rule 39). It is fixed for the whole gesture. */
internal sealed interface TouchTarget {
    data object Rail : TouchTarget

    data class Row(val key: String) : TouchTarget

    data object Other : TouchTarget
}
