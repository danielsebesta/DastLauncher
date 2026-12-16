package dev.sebesta.dastlauncher.feature.settings.ui

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.EmojiSymbols
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.drawable.toBitmap
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.pickerSummaryRes
import dev.sebesta.dastlauncher.feature.settings.search.searchEntry
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset
import kotlin.coroutines.cancellation.CancellationException

internal const val ICON_PACK_PICKER_LIST_TEST_TAG = "icon-pack-picker-list"

@Composable
internal fun IconPackPickerPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoadPreview: (suspend (String) -> Drawable?)? = null,
) {
    val selectedPack = state.selectedIconPacks.firstOrNull()
    val selectedPreset = selectedIconSourcePreset(
        state.selectedIconPacks,
        state.appearance.themedIcons,
        state.appearance.materialSymbolsDefault,
    )
    // Same opaque surface as [SettingsScreen]; the page body is screenshot-tested without the host wrapper.
    Surface(modifier = modifier) {
        SettingsPageColumn(modifier = Modifier.fillMaxSize().testTag(ICON_PACK_PICKER_LIST_TEST_TAG)) {
            SettingsGroup(stringResource(R.string.settings_icon_pack_picker_heading)) {
                SettingsCardGroup {
                    IconSourcePreset.catalog.forEach { preset ->
                        setting(preset.searchEntry()) {
                            IconPackOptionRow(
                                label = stringResource(preset.labelRes),
                                summary = stringResource(preset.pickerSummaryRes()),
                                leading = { Icon(imageVector = preset.leadingIcon(), contentDescription = null) },
                                selected = selectedPreset == preset,
                                enabled = !state.isLoading,
                                onClick = { onEvent(SettingsEvent.IconSourcePresetSelected(preset)) },
                            )
                        }
                    }
                    unindexed(state.installedIconPacks) { pack ->
                        IconPackOptionRow(
                            label = pack.label,
                            summary = if (pack.themed) stringResource(R.string.settings_icon_pack_themed) else null,
                            leading = { InstalledPackIcon(pack.packageName, onLoadPreview) },
                            selected = selectedPack == pack.packageName,
                            enabled = !state.isLoading,
                            onClick = { onEvent(SettingsEvent.IconPackSelected(pack.packageName)) },
                        )
                    }
                }
            }
            val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
            val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
            AnimatedVisibility(
                visible = selectedPreset == IconSourcePreset.MaterialSymbols,
                enter = fadeIn(effects) + expandVertically(spatial),
                exit = fadeOut(effects) + shrinkVertically(spatial),
                label = "unknown app icon fallback",
            ) {
                UnknownAppIconFallbackSection(
                    selected = state.appearance.unknownAppIconFallback,
                    enabled = !state.isLoading,
                    onEvent = onEvent,
                )
            }
        }
    }
}

private fun IconSourcePreset.leadingIcon(): ImageVector = when (this) {
    IconSourcePreset.System -> Icons.Outlined.Android
    IconSourcePreset.MaterialYou -> Icons.Outlined.Palette
    IconSourcePreset.MaterialSymbols -> Icons.Outlined.EmojiSymbols
}

@Composable
private fun IconPackOptionRow(
    label: String,
    summary: String?,
    leading: @Composable () -> Unit,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        enabled = enabled,
        leadingContent = leading,
        trailingContent = { RadioButton(selected = selected, onClick = null) },
        supportingContent = summary?.let { { Text(it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
    ) { Text(text = label) }
}

@Composable
private fun InstalledPackIcon(
    packageName: String,
    onLoadPreview: (suspend (String) -> Drawable?)?,
) {
    val context = LocalContext.current
    val loadPreview by rememberUpdatedState(onLoadPreview)
    val packPreview by produceState<Drawable?>(null, packageName) {
        value = loadPreviewSafely(loadPreview, packageName)
    }
    val appIcon = remember(packageName) {
        runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
    }
    val iconSizePx = with(LocalDensity.current) { Sizes.AppIconSmall.roundToPx() }
    val painter = remember(packPreview, appIcon, iconSizePx) {
        // Another app's drawable: one with no intrinsic size or too large to draw must not end the launcher.
        (packPreview ?: appIcon)?.let { icon ->
            runCatching { BitmapPainter(icon.toBitmap(iconSizePx, iconSizePx).asImageBitmap()) }.getOrNull()
        }
    }
    Crossfade(
        targetState = painter,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "installed pack icon",
    ) { loaded ->
        if (loaded != null) {
            Image(painter = loaded, contentDescription = null, modifier = Modifier.size(Sizes.AppIconSmall))
        } else {
            Icon(imageVector = Icons.Outlined.Extension, contentDescription = null)
        }
    }
}

/** A pack that fails while its preview loads shows the plain pack glyph instead; cancellation still propagates. */
@Suppress("TooGenericExceptionCaught")
private suspend fun loadPreviewSafely(load: (suspend (String) -> Drawable?)?, packageName: String): Drawable? = try {
    load?.invoke(packageName)
} catch (cancelled: CancellationException) {
    throw cancelled
} catch (_: RuntimeException) {
    null
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun IconPackPickerPagePreview() {
    DastLauncherTheme {
        IconPackPickerPage(
            state = SettingsUiState(
                isLoading = false,
                installedIconPacks = listOf(
                    InstalledIconPackOption("example.pack", "Sample icons", themed = false),
                    InstalledIconPackOption("example.themed", "Sample themed icons", themed = true),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun IconPackPickerPageMaterialSymbolsPreview() {
    DastLauncherTheme {
        IconPackPickerPage(
            state = SettingsUiState(
                isLoading = false,
                appearance = AppearanceSettings(materialSymbolsDefault = true),
                installedIconPacks = listOf(
                    InstalledIconPackOption("example.pack", "Sample icons", themed = false),
                ),
            ),
            onEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun IconPackPickerPageMaterialYouPreview() {
    DastLauncherTheme {
        IconPackPickerPage(
            state = SettingsUiState(
                isLoading = false,
                appearance = AppearanceSettings(themedIcons = true),
                installedIconPacks = listOf(
                    InstalledIconPackOption("example.pack", "Sample icons", themed = false),
                ),
            ),
            onEvent = {},
        )
    }
}
