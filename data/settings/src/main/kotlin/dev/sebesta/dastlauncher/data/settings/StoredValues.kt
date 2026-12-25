package dev.sebesta.dastlauncher.data.settings

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide

internal fun String?.toThumbSide(): ThumbSide =
    ThumbSide.entries.firstOrNull { it.name.equals(this, ignoreCase = true) } ?: ThumbSide.Right

internal fun Preferences.railLook(): RailLook {
    val earlier = RailLook.ofNamedSize(
        name = get(StoredKeys.LegacyRailSize),
        movedWithFinger = get(StoredKeys.LegacyRailFollowsFinger) ?: false,
    )
    return RailLook(
        letterSp = get(StoredKeys.RailLetterSp) ?: earlier.letterSp,
        spacingPercent = get(StoredKeys.RailSpacing) ?: earlier.spacingPercent,
    ).inRange()
}

internal fun MutablePreferences.setRailLook(look: RailLook) {
    val stored = look.inRange()
    set(StoredKeys.RailLetterSp, stored.letterSp)
    set(StoredKeys.RailSpacing, stored.spacingPercent)
    remove(StoredKeys.LegacyRailSize)
    remove(StoredKeys.LegacyRailFollowsFinger)
}

internal fun HomeRotation.toStoredValue(): String = when (this) {
    HomeRotation.FollowSystem -> "follow_system"
    HomeRotation.PortraitOnly -> "portrait_only"
}

internal fun String?.toHomeRotation(): HomeRotation = when (this) {
    "portrait_only" -> HomeRotation.PortraitOnly
    else -> HomeRotation.FollowSystem
}

internal fun String?.toFontSize(): FontSize = FontSize.fromKey(this?.lowercase())

internal fun Preferences.launcherFont(systemFont: Boolean): LauncherFont =
    if (systemFont) LauncherFont.System else LauncherFont.fromKey(get(StoredKeys.FontFamily))

internal fun Preferences.customFont(): CustomFont? {
    val fileName = get(StoredKeys.CustomFontFile)?.takeIf { it.isStoredCustomFontFileName() } ?: return null
    val displayName = get(StoredKeys.CustomFontName)?.takeIf { it.isNotBlank() }
    return CustomFont(fileName = fileName, displayName = displayName)
}

internal fun Int.toDimPercent(): Int {
    val step = AppearanceSettings.HOME_DIM_STEP_PERCENT
    val clamped = coerceIn(0, AppearanceSettings.MAX_HOME_DIM_PERCENT)
    return (clamped + step / 2) / step * step
}

internal fun Preferences.iconTweaks(): IconTweaks = IconTweaks(
    contrastPercent = (get(StoredKeys.IconContrast) ?: 0).coerceIn(0, IconTweaks.MAX_CONTRAST_PERCENT),
    invert = get(StoredKeys.IconInvert) ?: false,
)

internal fun AppearanceSettings.withImportedFont(imported: CustomFont?, active: Boolean): AppearanceSettings =
    copy(customFont = imported?.takeIf { active }, importedFont = imported)
