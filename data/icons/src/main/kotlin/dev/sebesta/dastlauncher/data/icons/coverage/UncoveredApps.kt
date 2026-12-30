package dev.sebesta.dastlauncher.data.icons.coverage

import android.os.Build
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.IconPackCatalog
import dev.sebesta.dastlauncher.data.icons.resolve.IconResolveRequest
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.resolve.ResolvedIcon
import dev.sebesta.dastlauncher.data.icons.resolve.SpecificIconLookup

internal class UncoveredApps(
    activePacks: List<IconPackCatalog>,
    private val themedIcons: Boolean,
    private val dayOfMonth: Int,
    private val drawableExists: (packPackage: String, drawableName: String) -> Boolean,
) {
    private val usablePacks = activePacks.filter { pack ->
        pack.installed && pack.drawableNames.isNotEmpty() && (!pack.themed || themedIcons)
    }

    fun among(apps: List<AppEntryId>, choices: Map<AppEntryId, PerAppIconChoice>): IconPackCoverage = IconPackCoverage(
        hasUsablePack = usablePacks.isNotEmpty(),
        uncovered = if (usablePacks.isEmpty()) {
            emptySet()
        } else {
            apps.filterNot { app -> choices[app].isShown() || isMappedByAPack(app) }.toSet()
        },
    )

    private fun PerAppIconChoice?.isShown(): Boolean = when (this) {
        null, PerAppIconChoice.Automatic -> false

        is PerAppIconChoice.PackDrawable ->
            loads && (!themed || themedIcons) && drawableExists(packPackage, drawableName)

        is PerAppIconChoice.PickedImage -> loads

        else -> true
    }

    private fun isMappedByAPack(app: AppEntryId): Boolean = usablePacks.any { pack ->
        val mapped = SpecificIconLookup.find(
            IconResolveRequest(
                packageName = app.packageName,
                className = app.activityName,
                themedIcons = themedIcons,
                apiLevel = Build.VERSION.SDK_INT,
                packs = listOf(pack),
                dayOfMonth = dayOfMonth,
            ),
        )
        mapped is ResolvedIcon.PackDrawable && drawableExists(mapped.packPackage, mapped.drawableName)
    }
}
