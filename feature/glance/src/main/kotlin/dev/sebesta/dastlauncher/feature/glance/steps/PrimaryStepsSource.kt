package dev.sebesta.dastlauncher.feature.glance.steps

internal suspend fun primaryStepsSource(
    sources: Set<String>,
    canOpen: (String) -> Boolean,
    countOf: suspend (String) -> Long,
): String? {
    val openable = sources.filter(canOpen).sorted()
    return if (openable.size > 1) openable.maxBy { countOf(it) } else openable.firstOrNull()
}
