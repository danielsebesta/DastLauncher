package dev.sebesta.dastlauncher.core.backup.internal

internal class JsonSyntax(message: String) : Exception(message)

internal fun jsonFail(message: String): Nothing = throw JsonSyntax(message)
