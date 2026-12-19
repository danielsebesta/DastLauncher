package dev.sebesta.dastlauncher.data.settings

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.ResettableStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

internal const val CUSTOM_FONTS_DIR = "fonts"

@Singleton
internal class AndroidCustomFontStore @Inject constructor(
    @ApplicationContext private val context: Context,
) : CustomFontStore {
    private val files = CustomFontFiles(File(context.filesDir, CUSTOM_FONTS_DIR), ::isLoadableFont)

    override suspend fun import(uri: Uri): FontImportResult = withContext(Dispatchers.IO) {
        runCatching { importFont(uri) }
            .getOrElse { FontImportResult.Rejected(FontImportResult.Rejection.Unreadable) }
    }

    private fun importFont(uri: Uri): FontImportResult {
        val resolver = context.contentResolver
        val descriptor = resolver.openAssetFileDescriptor(uri, "r")
            ?: return FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)
        return descriptor.use { parcelled ->
            if (parcelled.length > CustomFontFiles.MAX_FONT_BYTES) {
                return FontImportResult.Rejected(FontImportResult.Rejection.TooLarge)
            }
            val input = parcelled.createInputStream()
                ?: return FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)
            input.use { stream ->
                when (val staged = files.stage(stream)) {
                    is CustomFontFiles.StageResult.Staged -> files.install(staged.file, displayNameOf(uri))
                        ?.let { FontImportResult.Installed(it) }
                        ?: FontImportResult.Rejected(FontImportResult.Rejection.NotAFont)

                    CustomFontFiles.StageResult.TooLarge ->
                        FontImportResult.Rejected(FontImportResult.Rejection.TooLarge)

                    is CustomFontFiles.StageResult.Failed ->
                        FontImportResult.Rejected(FontImportResult.Rejection.Unreadable)
                }
            }
        }
    }

    private fun displayNameOf(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)?.takeIf { it.isNotBlank() }?.let { return it }
            }
        }
        return uri.lastPathSegment
    }

    override fun file(font: CustomFont): File? = files.file(font)

    override fun delete(font: CustomFont) = files.delete(font)

    private companion object {
        fun isLoadableFont(file: File): Boolean = runCatching {
            Typeface.createFromFile(file.absolutePath)
        }.getOrNull() != null
    }
}

internal class CustomFontsResettableStore @Inject constructor(
    @ApplicationContext context: Context,
) : ResettableStore {
    override val name: String = CUSTOM_FONTS_DIR

    private val directory = File(context.filesDir, CUSTOM_FONTS_DIR)

    override suspend fun reset() {
        withContext(Dispatchers.IO) { directory.deleteRecursively() }
    }
}
