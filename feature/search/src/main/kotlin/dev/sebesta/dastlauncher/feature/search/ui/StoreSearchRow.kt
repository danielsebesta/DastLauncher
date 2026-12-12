package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.StoreApp
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/** "Search “text” in the app store": hands the text to the installed store, which shows more apps (rule 66). */
@Composable
internal fun StoreSearchRow(text: String, store: StoreApp, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val storeName = store.name ?: stringResource(R.string.search_store_generic)
    AppRow(
        label = stringResource(R.string.search_store_row, text, storeName),
        onClick = onClick,
        icon = { StoreIcon() },
        modifier = modifier,
        backdrop = Backdrop.Surface,
    )
}

@Composable
private fun StoreIcon() {
    AppIconContainer(shape = AppIconShape.Circle) {
        Box(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_store),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Preview(widthDp = 360)
@Composable
private fun StoreSearchRowPreview() {
    SearchPreviewTheme { StoreSearchRow(text = "maps", store = StoreApp("Play Store"), onClick = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun StoreSearchRowSeveralStoresPreview() {
    SearchPreviewTheme { StoreSearchRow(text = "maps", store = StoreApp(null), onClick = {}) }
}
