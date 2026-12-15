package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import java.io.File

/**
 * The font files kept in the app's private storage for the custom font choice (parity C8). The settings
 * repository keeps only the [CustomFont] reference; this store owns the bytes: importing a picked document,
 * resolving a reference to its file and deleting it when the choice goes away.
 */
interface CustomFontStore {
    /**
     * Copies the document [uri] points at into private storage. The copy is validated as a font before it is
     * kept; a refusal keeps nothing.
     */
    suspend fun import(uri: Uri): FontImportResult

    /** The stored file [font] names, or null when it is not there (deleted, or never copied). */
    fun file(font: CustomFont): File?

    /** Deletes the stored file [font] names; a missing file is not an error. */
    fun delete(font: CustomFont)
}
