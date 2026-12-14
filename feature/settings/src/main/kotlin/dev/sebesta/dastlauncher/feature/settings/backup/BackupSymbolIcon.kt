package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.data.icons.R as IconsR

/** Leading Material Symbol badge for a backup action row, matching the settings root section badges. */
@Composable
internal fun BackupSymbolIcon(
    symbol: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val codepoint = MaterialSymbolCatalog.codepointOf(symbol) ?: return
    val fontFamily = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
    Box(
        modifier = modifier
            .size(Sizes.AppIcon)
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = String(Character.toChars(codepoint)),
            color = contentColor,
            fontFamily = fontFamily,
            fontSize = Sizes.RowIcon.value.sp,
        )
    }
}
