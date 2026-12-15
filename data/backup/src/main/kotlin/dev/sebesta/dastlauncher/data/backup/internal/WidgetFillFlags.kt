package dev.sebesta.dastlauncher.data.backup.internal

/** The widget's fill-screen flag; a file without the field, or with an unreadable one, reads as false. */
internal fun JsonValue.Obj.fillsScreenFlag(): Boolean = bool("fillsScreen") ?: false

/** The widget's replace-clock flag; a file without the field, or with an unreadable one, reads as false. */
internal fun JsonValue.Obj.replacesClockFlag(): Boolean = bool("replacesClock") ?: false
