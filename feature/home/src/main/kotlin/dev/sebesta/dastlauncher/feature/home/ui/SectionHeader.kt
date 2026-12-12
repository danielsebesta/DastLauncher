package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.data.SYMBOLS_SECTION
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/** The letter above a section. Plain text, announced as a heading so heading navigation reads the list. */
@Composable
internal fun SectionHeader(
    key: String,
    thumbSide: ThumbSide,
    alpha: () -> Float,
    modifier: Modifier = Modifier,
) {
    val description = if (key == SYMBOLS_SECTION) {
        stringResource(R.string.home_rail_symbols)
    } else {
        stringResource(R.string.home_section_heading, key)
    }
    Text(
        text = key,
        style = MaterialTheme.typography.titleMedium,
        color = onWallpaperVariant(),
        textAlign = if (thumbSide == ThumbSide.Right) TextAlign.Right else TextAlign.Left,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = HomeTokens.RowMinHeight / 2)
            .graphicsLayer { this.alpha = alpha() }
            .padding(horizontal = HomeTokens.RowHorizontalPadding)
            .semantics {
                heading()
                contentDescription = description
            },
    )
}

@Preview(widthDp = 360)
@Composable
private fun SectionHeaderPreview() {
    DastLauncherTheme {
        SectionHeader(key = "C", thumbSide = ThumbSide.Right, alpha = { 1f })
    }
}

@Preview(widthDp = 360)
@Composable
private fun SectionHeaderSymbolsLeftPreview() {
    DastLauncherTheme {
        SectionHeader(key = SYMBOLS_SECTION, thumbSide = ThumbSide.Left, alpha = { 1f })
    }
}
