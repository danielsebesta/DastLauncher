package dev.sebesta.dastlauncher.feature.home

import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackCatalog
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.asMonogram
import dev.sebesta.dastlauncher.feature.home.data.iconChoiceId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

internal fun AppEntry.allowsIconChange(): Boolean =
    profileKind != ProfileKind.Private && !isSelf

internal fun PerAppIconChoice.toIconSelection(): IconSelection = when (this) {
    PerAppIconChoice.Automatic -> IconSelection.System

    PerAppIconChoice.AppIcon,
    is PerAppIconChoice.ConvertedAppIcon,
    is PerAppIconChoice.PickedImage,
    -> IconSelection.Unlisted

    is PerAppIconChoice.PackDrawable -> IconSelection.Pack(packPackage)

    is PerAppIconChoice.BundledSymbol -> IconSelection.Symbol(symbolName)

    is PerAppIconChoice.Monogram -> IconSelection.Monogram(text)
}

internal fun IconChoice.toStoredChoice(): PerAppIconChoice? = when (this) {
    IconChoice.System -> PerAppIconChoice.Automatic

    is IconChoice.Pack -> {
        if (packageName.isBlank() || drawableName.isBlank()) {
            null
        } else {
            PerAppIconChoice.PackDrawable(
                packPackage = packageName,
                drawableName = drawableName,
                loads = true,
                themed = themed,
            )
        }
    }

    is IconChoice.Symbol ->
        if (MaterialSymbolCatalog.contains(name)) PerAppIconChoice.BundledSymbol(name) else null

    is IconChoice.Monogram -> text.asMonogram()?.let { PerAppIconChoice.Monogram(it) }
}

internal fun iconPickerModel(
    entry: AppEntry,
    choices: Map<AppEntryId, PerAppIconChoice>,
    packs: List<InstalledIconPackOption>,
    drawableNames: Map<String, String>,
): IconPickerModel = iconPickerModel(
    stored = choices[entry.id] ?: PerAppIconChoice.Automatic,
    packs = packs,
    drawableNames = drawableNames,
)

internal fun shortcutIconPickerModel(
    key: ShortcutKey,
    profiles: List<AppProfile>,
    choices: Map<AppEntryId, PerAppIconChoice>,
    packs: List<InstalledIconPackOption>,
    drawableNames: Map<String, String>,
): IconPickerModel {
    val id = key.iconChoiceId(profiles) ?: return IconPickerModel()
    return iconPickerModel(
        stored = choices[id] ?: PerAppIconChoice.Automatic,
        packs = packs,
        drawableNames = drawableNames,
    )
}

private fun iconPickerModel(
    stored: PerAppIconChoice,
    packs: List<InstalledIconPackOption>,
    drawableNames: Map<String, String>,
): IconPickerModel {
    val offered = packs.mapNotNull { pack ->
        val drawable = drawableNames[pack.packageName] ?: return@mapNotNull null
        IconPickerModel.Pack(
            packageName = pack.packageName,
            label = pack.label,
            themed = pack.themed,
            drawableName = drawable,
        )
    }
    return IconPickerModel(
        selection = stored.toIconSelection(),
        packs = offered,
        monogram = (stored as? PerAppIconChoice.Monogram)?.text.orEmpty(),
        adjustment = (stored as? PerAppIconChoice.ConvertedAppIcon)?.conversion ?: IconConversion.NEUTRAL,
    )
}

internal data class ListedPacks(
    val packs: List<InstalledIconPackOption> = emptyList(),
    val drawableNames: Map<String, String> = emptyMap(),
)

internal object IdleIconChoices : PerAppIconChoiceRepository {
    override val choices: Flow<Map<AppEntryId, PerAppIconChoice>> = flowOf(emptyMap())

    override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice) = false

    override suspend fun clearChoice(id: AppEntryId) = Unit
}

internal object IdleIconPacks : InstalledIconPackCatalog {
    override val installedIconPacks = MutableStateFlow<List<InstalledIconPackOption>>(emptyList())

    override suspend fun refreshCatalog() = Unit

    override suspend fun previewIcon(packageName: String): Drawable? = null

    override suspend fun previewDrawableName(packageName: String): String? = null
}
