package dev.sebesta.dastlauncher.feature.search.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class ClipboardResultCopier @Inject constructor(
    @ApplicationContext context: Context,
) : ResultCopier {
    private val clipboard = context.getSystemService(ClipboardManager::class.java)

    override fun copy(text: String): Boolean {
        clipboard.setPrimaryClip(ClipData.newPlainText(null, text))
        // Android 13 shows its own confirmation, and asks apps not to add another (rule 54).
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    }
}
