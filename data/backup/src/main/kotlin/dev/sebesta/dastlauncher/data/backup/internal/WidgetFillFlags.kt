package dev.sebesta.dastlauncher.data.backup.internal

internal fun JsonValue.Obj.fillsScreenFlag(): Boolean = bool("fillsScreen") ?: false

internal fun JsonValue.Obj.replacesClockFlag(): Boolean = bool("replacesClock") ?: false
