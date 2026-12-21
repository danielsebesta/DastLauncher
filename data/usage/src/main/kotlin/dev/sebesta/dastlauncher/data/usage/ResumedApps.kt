package dev.sebesta.dastlauncher.data.usage

fun interface ResumedApps {
    fun resumedBetween(fromMillis: Long, toMillis: Long): List<String>?

    companion object {
        val None = ResumedApps { _, _ -> null }
    }
}
