package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.search.R

/** The Enter key on the best match, so that the highlight is never colour alone (section 5). */
@Composable
internal fun BestMatchMark(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.search_ic_enter),
        contentDescription = stringResource(R.string.search_best_match),
        modifier = modifier,
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}

@Preview
@Composable
private fun BestMatchMarkPreview() {
    DastLauncherTheme { BestMatchMark() }
}
