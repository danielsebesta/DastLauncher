package dev.sebesta.dastlauncher.data.search

import java.io.InputStream

fun interface ContactPhotoOpener {
    fun open(photoUri: String): InputStream?
}
