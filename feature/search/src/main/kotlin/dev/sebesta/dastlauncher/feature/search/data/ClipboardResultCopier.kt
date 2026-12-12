package dev.sebesta.dastlauncher.feature.search.data

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.feature.search.R
import javax.inject.Inject

internal class ClipboardResultCopier @Inject constructor(
    @ApplicationContext private val context: Context,
) : ResultCopier {
    private val clipboard = context.getSystemService(ClipboardManager::class.java)

    override fun copy(text: String): Boolean {
        clipboard.setPrimaryClip(ClipData.newPlainText(null, text))
        // Android 13 shows its own confirmation, and asks apps not to add another (rule 54).
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
    }

    override fun copyBoolean(value: Boolean): Boolean =
        copy(context.getString(if (value) R.string.search_boolean_true else R.string.search_boolean_false))
}
