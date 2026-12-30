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
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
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
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.InstalledIconPackOption
import dev.sebesta.dastlauncher.data.icons.preset.IconSourcePreset
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.pickerSummaryRes
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.searchEntry
import dev.sebesta.dastlauncher.feature.settings.selectedIconSourcePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

internal const val ICONS_PAGE_LIST_TEST_TAG = "icons-page-list"

@Composable
internal fun IconsSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    onLoadPreview: (suspend (String) -> Drawable?)? = null,
) {
    val selectedPack = state.selectedIconPacks.firstOrNull()
    val selectedPreset = selectedIconSourcePreset(
        state.selectedIconPacks,
        state.appearance.originalIcons,
    )
    Surface(modifier = modifier) {
        SettingsPageColumn(modifier = Modifier.fillMaxSize().testTag(ICONS_PAGE_LIST_TEST_TAG)) {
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
                }
            }
            if (state.installedIconPacks.isNotEmpty()) {
                SettingAnchor(SearchableSetting.IconPacks) {
                    SettingsGroup(stringResource(R.string.settings_icon_packs_heading)) {
                        SettingsCardGroup {
                            unindexed(state.installedIconPacks) { pack ->
                                IconPackOptionRow(
                                    label = pack.label,
                                    summary = null,
                                    leading = { InstalledPackIcon(pack.packageName, onLoadPreview) },
                                    selected = selectedPack == pack.packageName,
                                    enabled = !state.isLoading,
                                    onClick = { onEvent(SettingsEvent.IconPackSelected(pack.packageName)) },
                                )
                            }
                        }
                    }
                }
            }
            if (selectedPack != null) {
                SettingsCardGroup {
                    setting(SearchableSetting.IconCoverage) {
                        SettingsNavigationRow(
                            title = stringResource(R.string.settings_icon_coverage_title),
                            summary = stringResource(R.string.settings_icon_coverage_summary),
                            onClick = { onEvent(SettingsEvent.PageOpened(SettingsPage.IconCoverage)) },
                            enabled = !state.isLoading,
                        )
                    }
                }
            }
            IconLookGroup(state, onEvent)
        }
    }
}

private fun IconSourcePreset.leadingIcon(): ImageVector = when (this) {
    IconSourcePreset.MaterialYou -> Icons.Outlined.Palette
    IconSourcePreset.Original -> Icons.Outlined.Apps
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
    SettingsRadioRow(
        title = label,
        selected = selected,
        onClick = onClick,
        summary = summary,
        enabled = enabled,
        leadingContent = leading,
    )
}

@Composable
private fun InstalledPackIcon(
    packageName: String,
    onLoadPreview: (suspend (String) -> Drawable?)?,
) {
    val context = LocalContext.current
    val loadPreview by rememberUpdatedState(onLoadPreview)
    val iconSizePx = with(LocalDensity.current) { Sizes.AppIconSmall.roundToPx() }
    val painter by produceState<BitmapPainter?>(null, packageName, iconSizePx) {
        val preview = loadPreviewSafely(loadPreview, packageName)
        value = withContext(Dispatchers.Default) {
            val icon = preview ?: runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
            icon?.let { found ->
                runCatching { BitmapPainter(found.toBitmap(iconSizePx, iconSizePx).asImageBitmap()) }.getOrNull()
            }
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
private fun IconsSettingsPagePreview() {
    DastLauncherTheme {
        IconsSettingsPage(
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
private fun IconsSettingsPageOriginalPreview() {
    DastLauncherTheme {
        IconsSettingsPage(
            state = SettingsUiState(
                isLoading = false,
                appearance = AppearanceSettings(originalIcons = true),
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
private fun IconsSettingsPageMaterialYouPreview() {
    DastLauncherTheme {
        IconsSettingsPage(
            state = SettingsUiState(
                isLoading = false,
                appearance = AppearanceSettings(),
                installedIconPacks = listOf(
                    InstalledIconPackOption("example.pack", "Sample icons", themed = false),
                ),
            ),
            onEvent = {},
        )
    }
}
