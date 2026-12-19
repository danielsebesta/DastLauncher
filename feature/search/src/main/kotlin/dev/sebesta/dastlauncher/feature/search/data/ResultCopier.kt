package dev.sebesta.dastlauncher.feature.search.data

internal interface ResultCopier {
    fun copy(text: String): Boolean

    fun copyBoolean(value: Boolean): Boolean = copy(if (value) "true" else "false")
}
