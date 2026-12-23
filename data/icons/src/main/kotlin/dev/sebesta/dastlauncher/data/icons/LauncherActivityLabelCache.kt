package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.monogramFromDisplayLabel
import java.util.Locale

internal class LauncherActivityLabel(private val text: String) {
    fun monogram(locale: Locale): String = monogramFromDisplayLabel(text, locale)

    override fun toString(): String = "LauncherActivityLabel(redacted)"
}

internal class LauncherActivityLabelCache(
    private val locale: () -> Locale = { Locale.getDefault() },
) {
    private val labels = mutableMapOf<String, LauncherActivityLabel?>()

    @Synchronized
    fun monogramFor(id: AppEntryId, loadLabel: () -> CharSequence?): String {
        val label = labelFor(id.packageName) { loadLabel() }
        return label?.monogram(locale()) ?: monogramFromDisplayLabel("", locale())
    }

    @Synchronized
    fun forget(packageName: String) {
        labels.remove(packageName)
    }

    @Synchronized
    private fun labelFor(packageName: String, load: () -> CharSequence?): LauncherActivityLabel? {
        labels[packageName]?.let { return it }
        val loaded = load()?.toString()?.takeIf { it.isNotBlank() }?.let(::LauncherActivityLabel)
        if (loaded != null) labels[packageName] = loaded
        return loaded
    }
}
