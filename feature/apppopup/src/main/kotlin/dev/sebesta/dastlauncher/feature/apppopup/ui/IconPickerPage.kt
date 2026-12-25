package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.graphics.drawable.Drawable
import android.widget.ImageView
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.IconChoice
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.asMonogram
import kotlin.coroutines.cancellation.CancellationException
import dev.sebesta.dastlauncher.data.icons.R as IconsR

private const val SYMBOL_COLUMNS = 4

@Composable
internal fun IconPickerPage(
    model: IconPickerModel,
    onChoose: (IconChoice) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    onAdjust: (() -> Unit)? = null,
    loadPreview: (suspend (String) -> Drawable?)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val storedMonogram = (model.selection as? IconSelection.Monogram)?.text
    var draft by rememberSaveable(model.monogram, storedMonogram) {
        mutableStateOf(storedMonogram ?: model.monogram)
    }
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_change_icon)),
            onClose = onCancel,
            icon = icon?.let { appIcon ->
                { Box(Modifier.size(AppSheetTokens.HeaderIcon), contentAlignment = Alignment.Center) { appIcon() } }
            },
        )
        ChoiceRow(
            label = stringResource(R.string.apppopup_icon_system),
            supporting = stringResource(R.string.apppopup_icon_system_summary),
            selected = model.selection is IconSelection.System,
            onClick = { onChoose(IconChoice.System) },
        )
        onAdjust?.let { AdjustRow(it) }
        if (model.packs.isNotEmpty()) {
            BlockHeading(text = stringResource(R.string.apppopup_heading_icon_packs))
            for (pack in model.packs) {
                ChoiceRow(
                    label = pack.label,
                    supporting = if (pack.themed) stringResource(R.string.apppopup_icon_themed) else null,
                    selected = (model.selection as? IconSelection.Pack)?.packageName == pack.packageName,
                    onClick = {
                        onChoose(
                            IconChoice.Pack(
                                packageName = pack.packageName,
                                drawableName = pack.drawableName,
                                themed = pack.themed,
                            ),
                        )
                    },
                    leading = { PackGlyph(packageName = pack.packageName, loadPreview = loadPreview) },
                )
            }
        }
        BlockHeading(text = stringResource(R.string.apppopup_heading_symbols))
        SymbolGrid(
            selectedName = (model.selection as? IconSelection.Symbol)?.name,
            onChoose = onChoose,
        )
        BlockHeading(text = stringResource(R.string.apppopup_heading_monogram))
        MonogramChoice(
            draft = draft,
            onDraft = { draft = it },
            selected = storedMonogram != null && storedMonogram == draft.asMonogram(),
            onChoose = onChoose,
        )
    }
}

@Composable
private fun AdjustRow(onAdjust: () -> Unit) {
    SettingsNavigationRow(
        title = stringResource(R.string.apppopup_adjust_icon),
        summary = stringResource(R.string.apppopup_adjust_icon_summary),
        onClick = onAdjust,
        icon = rememberVectorPainter(Icons.Outlined.Tune),
    )
}

@Composable
private fun ChoiceRow(
    label: String,
    supporting: String?,
    selected: Boolean,
    onClick: () -> Unit,
    leading: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clip(MaterialTheme.shapes.large)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = Spacing.Medium),
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            if (!supporting.isNullOrBlank()) {
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        RadioButton(selected = selected, onClick = null)
    }
}

@Suppress("TooGenericExceptionCaught")
@Composable
private fun PackGlyph(
    packageName: String,
    loadPreview: (suspend (String) -> Drawable?)?,
) {
    val preview by produceState<Drawable?>(initialValue = null, packageName, loadPreview) {
        value = try {
            loadPreview?.invoke(packageName)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: RuntimeException) {
            null
        }
    }
    Crossfade(
        targetState = preview,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "icon pack preview",
    ) { drawable ->
        if (drawable == null) {
            Box(
                modifier = Modifier
                    .size(Sizes.AppIconSmall)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small),
            )
        } else {
            AndroidView(
                modifier = Modifier.size(Sizes.AppIconSmall),
                factory = { context -> ImageView(context) },
                update = { view -> view.setImageDrawable(drawable) },
            )
        }
    }
}

@Composable
private fun SymbolGrid(
    selectedName: String?,
    onChoose: (IconChoice) -> Unit,
) {
    val font = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
    val rows = MaterialSymbolCatalog.all().chunked(SYMBOL_COLUMNS)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(Spacing.Small),
    ) {
        for (row in rows) {
            Row(Modifier.fillMaxWidth()) {
                for (entry in row) {
                    SymbolCell(
                        codepoint = entry.codepoint,
                        label = stringResource(entry.labelRes),
                        selected = entry.name == selectedName,
                        font = font,
                        onClick = { onChoose(IconChoice.Symbol(entry.name)) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(SYMBOL_COLUMNS - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SymbolCell(
    codepoint: Int,
    label: String,
    selected: Boolean,
    font: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glyph = remember(codepoint) { String(Character.toChars(codepoint)) }
    Box(
        modifier = modifier
            .heightIn(min = Sizes.MinTouchTarget)
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = label }
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = glyph,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            fontFamily = font,
            fontSize = Sizes.RowIcon.value.sp,
        )
    }
}

@Composable
private fun MonogramChoice(
    draft: String,
    onDraft: (String) -> Unit,
    selected: Boolean,
    onChoose: (IconChoice) -> Unit,
) {
    val apply = {
        val monogram = draft.asMonogram()
        if (monogram != null) onChoose(IconChoice.Monogram(monogram))
    }
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = draft,
            onValueChange = { onDraft(it.take(MONOGRAM_FIELD_CHARS)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.Large),
            label = { Text(text = stringResource(R.string.apppopup_monogram_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { apply() }),
        )
        ChoiceRow(
            label = stringResource(R.string.apppopup_monogram_apply),
            supporting = draft.asMonogram(),
            selected = selected,
            onClick = apply,
        )
    }
}

private const val MONOGRAM_FIELD_CHARS = 2

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun IconPickerPagePreview() {
    DastLauncherTheme {
        IconPickerPage(
            model = IconPickerModel(
                selection = IconSelection.Symbol("home"),
                packs = listOf(
                    IconPickerModel.Pack("example.pack", "Sample icons", themed = false, drawableName = "inbox"),
                    IconPickerModel.Pack("example.themed", "Themed icons", themed = true, drawableName = "glyph"),
                ),
                monogram = "M",
            ),
            onChoose = {},
            onCancel = {},
        )
    }
}
