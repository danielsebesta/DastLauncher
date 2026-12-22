package dev.sebesta.dastlauncher.feature.home.demo

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind

@Immutable
internal data class HomeDemoSection(val label: String, val apps: List<AppEntry> = emptyList())

internal object HomeDemoSections {
    const val MAX_SECTIONS = 9
    private const val APPS_PER_SECTION = 2

    val Letters: List<HomeDemoSection> = "ACDGMNPSW".map { HomeDemoSection(it.toString()) }

    fun of(index: AppIndex): List<HomeDemoSection> {
        val full = index.sections
            .filter { it.label != AppSection.OTHER }
            .mapNotNull { section ->
                val apps = section.entries
                    .filter { it.hiddenLevel == HiddenLevel.Shown && it.profileKind == ProfileKind.Personal }
                    .take(APPS_PER_SECTION)
                if (apps.isEmpty()) null else HomeDemoSection(section.label, apps)
            }
        if (full.size <= MAX_SECTIONS) return full.ifEmpty { Letters }
        return List(MAX_SECTIONS) { slot -> full[slot * full.lastIndex / (MAX_SECTIONS - 1)] }
    }
}
