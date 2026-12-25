package dev.sebesta.dastlauncher.data.backup

fun interface IconNotationReader {
    fun read(notation: String): IconNotation?
}
