package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.designsystem.component.ConnectedButtonGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SavedDraft
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroupScope
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSliderRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.rememberSavedDraft
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.icons.LocalIconAdjustment
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversionSource
import dev.sebesta.dastlauncher.data.icons.iconsAreThemed
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun AdjustIconPage(
    adjustment: IconConversion,
    onAdjust: (IconConversion) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    themed: Boolean = iconsAreThemed(),
    icon: (@Composable () -> Unit)? = null,
) {
    val draft = rememberSavedDraft(adjustment, onAdjust)
    val shown = draft.shown
    val changed = shown.takeIf { draft.touched }
    Column(modifier.fillMaxWidth()) {
        SheetHeader(header = HeaderModel(title = stringResource(R.string.apppopup_adjust_icon)), onClose = onCancel)
        icon?.let { shownIcon ->
            LargeIcon {
                CompositionLocalProvider(LocalIconAdjustment provides changed, content = shownIcon)
            }
        }
        Column(
            modifier = Modifier.padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            if (themed) {
                ConnectedButtonGroup(
                    options = OFFERED_SOURCES,
                    selected = shown.source,
                    onSelect = { source -> draft.change { it.copy(source = source) } },
                    label = { stringResource(it.label()) },
                )
            }
            SegmentedCardGroup {
                if (themed && shown.makesGlyph) {
                    glyphControls(draft)
                } else {
                    colourControls(draft)
                }
            }
            TextButton(onClick = { draft.change { IconConversion.NEUTRAL } }, enabled = !shown.isNeutral) {
                Text(text = stringResource(R.string.apppopup_reset_icon))
            }
        }
    }
}

@Composable
private fun LargeIcon(icon: @Composable () -> Unit) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large)
            .clearAndSetSemantics {}
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(Spacing.ExtraLarge),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density * PREVIEW_ENLARGEMENT, density.fontScale),
            content = icon,
        )
    }
}

private fun SegmentedCardGroupScope.glyphControls(draft: SavedDraft<IconConversion>) {
    val shown = draft.shown
    invertRow(draft)
    percentRow(
        title = R.string.apppopup_adjust_size,
        value = shown.glyphScalePercent,
        range = IconConversion.MIN_GLYPH_SCALE_PERCENT..IconConversion.MAX_GLYPH_SCALE_PERCENT,
        draft = draft,
    ) { percent -> copy(glyphScalePercent = percent) }
    percentRow(
        title = R.string.apppopup_adjust_thickness,
        value = shown.outlinePercent,
        range = 0..IconConversion.MAX_OUTLINE_PERCENT,
        draft = draft,
    ) { percent -> copy(outlinePercent = percent) }
    percentRow(
        title = R.string.apppopup_adjust_background,
        value = shown.backgroundTolerancePercent,
        range = 0..IconConversion.MAX_TOLERANCE_PERCENT,
        draft = draft,
    ) { percent -> copy(backgroundTolerancePercent = percent) }
}

private fun SegmentedCardGroupScope.colourControls(draft: SavedDraft<IconConversion>) {
    invertRow(draft)
    percentRow(
        title = R.string.apppopup_adjust_contrast,
        value = draft.shown.contrastPercent ?: 0,
        range = 0..IconConversion.MAX_CONTRAST_PERCENT,
        draft = draft,
    ) { percent -> copy(contrastPercent = percent) }
}

private fun SegmentedCardGroupScope.invertRow(draft: SavedDraft<IconConversion>) {
    item {
        SettingsSwitchRow(
            title = stringResource(R.string.apppopup_adjust_invert),
            checked = draft.shown.invert,
            onCheckedChange = { invert -> draft.change { it.copy(invert = invert) } },
        )
    }
}

private fun SegmentedCardGroupScope.percentRow(
    title: Int,
    value: Int,
    range: IntRange,
    draft: SavedDraft<IconConversion>,
    edit: IconConversion.(Int) -> IconConversion,
) {
    item {
        SettingsSliderRow(
            title = stringResource(title),
            value = value,
            valueRange = range,
            step = PERCENT_STEP,
            valueLabel = { stringResource(R.string.apppopup_adjust_percent, it) },
            onValueChange = { percent -> draft.preview { it.edit(percent) } },
            onValueChangeFinished = { percent -> draft.finish { it.edit(percent) } },
        )
    }
}

private fun IconConversionSource.label(): Int = when (this) {
    IconConversionSource.Automatic, IconConversionSource.MonochromeLayer -> R.string.apppopup_adjust_source_automatic
    IconConversionSource.AdaptiveForeground -> R.string.apppopup_adjust_source_symbol
    IconConversionSource.ComposedIcon -> R.string.apppopup_adjust_source_whole
    IconConversionSource.ColourIcon -> R.string.apppopup_adjust_source_colour
}

private val OFFERED_SOURCES = listOf(
    IconConversionSource.Automatic,
    IconConversionSource.AdaptiveForeground,
    IconConversionSource.ComposedIcon,
    IconConversionSource.ColourIcon,
)

private const val PREVIEW_ENLARGEMENT = 2f
private const val PERCENT_STEP = 5

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun AdjustIconPagePreview() {
    DastLauncherTheme {
        AdjustIconPage(
            adjustment = IconConversion(invert = true),
            onAdjust = {},
            onCancel = {},
            icon = { LetterIcon(label = "Maps", profile = ProfileKind.Personal) },
        )
    }
}
