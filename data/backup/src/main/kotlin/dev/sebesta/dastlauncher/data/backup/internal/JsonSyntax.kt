package dev.sebesta.dastlauncher.data.backup.internal

internal class JsonSyntax(message: String) : Exception(message)

internal fun jsonFail(message: String): Nothing = throw JsonSyntax(message)
