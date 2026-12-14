package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.monogramFromDisplayLabel
import java.util.Locale

/** Label text for one package; never logged because launcher labels may name Private Space apps. */
internal class LauncherActivityLabel(private val text: String) {
    fun monogram(locale: Locale): String = monogramFromDisplayLabel(text, locale)

    override fun toString(): String = "LauncherActivityLabel(redacted)"
}

/**
 * Caches launcher activity labels per package so symbol resolution does not query PackageManager every frame.
 * Entries drop when the package changes ([forget]).
 */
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
        if (packageName !in labels) {
            labels[packageName] = load()?.toString()?.takeIf { it.isNotBlank() }?.let(::LauncherActivityLabel)
        }
        return labels[packageName]
    }
}
