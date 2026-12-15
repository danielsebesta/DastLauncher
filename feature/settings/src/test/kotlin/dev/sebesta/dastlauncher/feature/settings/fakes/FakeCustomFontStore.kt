package dev.sebesta.dastlauncher.feature.settings.fakes

import android.net.Uri
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.data.settings.CustomFontStore
import dev.sebesta.dastlauncher.data.settings.FontImportResult
import java.io.File

/** Answers font imports without touching storage; [importResult] is what the next pick comes to. */
class FakeCustomFontStore(
    var importResult: FontImportResult = FontImportResult.Rejected(FontImportResult.Rejection.Unreadable),
) : CustomFontStore {
    val deleted = mutableListOf<CustomFont>()

    override suspend fun import(uri: Uri): FontImportResult = importResult

    override fun file(font: CustomFont): File? = null

    override fun delete(font: CustomFont) {
        deleted += font
    }
}
