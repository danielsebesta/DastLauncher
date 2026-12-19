package dev.sebesta.dastlauncher.data.settings

import android.net.Uri
import java.io.File

interface CustomFontStore {
    suspend fun import(uri: Uri): FontImportResult

    fun file(font: CustomFont): File?

    fun delete(font: CustomFont)
}
