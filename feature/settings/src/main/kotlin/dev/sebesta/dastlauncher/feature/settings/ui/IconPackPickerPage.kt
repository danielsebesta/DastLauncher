package dev.sebesta.dastlauncher.feature.settings.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.items
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.pickerSummaryRes
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset
import dev.sebesta.dastlauncher.data.icons.R as IconsR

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
    LazyColumn(
        modifier = modifier.testTag(ICON_PACK_PICKER_LIST_TEST_TAG),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        item(key = "icon-pack-description") {
            SectionHeader(
                text = stringResource(R.string.settings_icon_pack_picker_heading),
                backdrop = Backdrop.Surface,
            )
        }
        item(key = "icon-pack-options") {
            SegmentedCardGroup {
                items(IconSourcePreset.catalog) { preset ->
                    IconPackOptionRow(
                        label = stringResource(preset.labelRes),
                        summary = stringResource(preset.pickerSummaryRes()),
                        iconPackPackage = null,
                        selected = selectedPreset == preset,
                        enabled = !state.isLoading,
                        onClick = { onEvent(SettingsEvent.IconSourcePresetSelected(preset)) },
                    )
                }
                items(state.installedIconPacks) { pack ->
                    IconPackOptionRow(
                        label = pack.label,
                        summary = if (pack.themed) stringResource(R.string.settings_icon_pack_themed) else null,
                        iconPackPackage = pack.packageName,
                        selected = selectedPack == pack.packageName,
                        enabled = !state.isLoading,
                        onClick = { onEvent(SettingsEvent.IconPackSelected(pack.packageName)) },
                        onLoadPreview = onLoadPreview,
                    )
                }
            }
        }
        if (selectedPreset == IconSourcePreset.MaterialSymbols) {
            unknownAppIconFallbackSection(
                selected = state.appearance.unknownAppIconFallback,
                enabled = !state.isLoading,
                onEvent = onEvent,
            )
        }
    }
}

@Composable
private fun IconPackOptionRow(
    label: String,
    summary: String?,
    iconPackPackage: String?,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onLoadPreview: (suspend (String) -> Drawable?)? = null,
) {
    ListItem(
        onClick = onClick,
        enabled = enabled,
        leadingContent = { IconPackPreviewIcon(iconPackPackage, onLoadPreview) },
        trailingContent = { RadioButton(selected = selected, onClick = null) },
        supportingContent = summary?.let { { Text(it) } },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
    ) { Text(text = label) }
}

@Composable
private fun IconPackPreviewIcon(
    packageName: String?,
    onLoadPreview: (suspend (String) -> Drawable?)?,
) {
    val context = LocalContext.current
    val font = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
    val packPreview by produceState<Drawable?>(null, packageName) {
        value = packageName?.let { onLoadPreview?.invoke(it) }
    }
    val appIcon = remember(packageName) {
        packageName?.let { name ->
            runCatching { context.packageManager.getApplicationIcon(name) }.getOrNull()
        }
    }
    val painter = remember(packPreview, appIcon) {
        (packPreview ?: appIcon)?.let { BitmapPainter(it.toBitmap().asImageBitmap()) }
    }
    if (painter != null) {
        Image(painter = painter, contentDescription = null, modifier = Modifier.size(Sizes.AppIconSmall))
    } else {
        val codepoint = MaterialSymbolCatalog.codepointOf("settings") ?: return
        Text(
            text = String(Character.toChars(codepoint)),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = font,
            fontSize = Sizes.RowIcon.value.sp,
        )
    }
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
