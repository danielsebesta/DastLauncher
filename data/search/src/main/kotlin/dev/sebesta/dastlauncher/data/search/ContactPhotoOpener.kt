package dev.sebesta.dastlauncher.data.search

import java.io.InputStream

/** Opens a contact's photo stream in memory; returns null without `READ_CONTACTS` or when the photo is unreadable. */
fun interface ContactPhotoOpener {
    fun open(photoUri: String): InputStream?
}
