package dev.sebesta.dastlauncher.data.usage

fun interface ResumedApps {
    fun resumedBetween(fromMillis: Long, toMillis: Long): List<String>?
}
