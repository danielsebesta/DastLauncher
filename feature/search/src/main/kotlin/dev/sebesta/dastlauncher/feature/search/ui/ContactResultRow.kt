package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * A contact found by name: its photo (or monogram placeholder/fallback), the name and the number that would be
 * dialled. Tapping opens the contact in the contacts app (section 2.2). [highlighted] marks the best match (rule 31).
 */
@Composable
internal fun ContactResultRow(
    row: SearchRow.Contact,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoLoader: ContactPhotoLoader? = null,
) {
    AppRow(
        label = row.name,
        onClick = onClick,
        icon = { ContactIcon(row = row, photoLoader = photoLoader) },
        modifier = modifier.highlightedIf(highlighted),
        preview = row.number?.let { number -> { ContactNumber(number) } },
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = if (highlighted) ({ BestMatchMark() }) else null,
    )
}

@Composable
private fun ContactIcon(row: SearchRow.Contact, photoLoader: ContactPhotoLoader?) {
    AppIconContainer {
        Box(modifier = Modifier.fillMaxSize()) {
            val photoUri = row.photoUri
            val imageLoader = photoLoader?.imageLoader
            val context = LocalContext.current
            val sizePx = with(LocalDensity.current) { Sizes.AppIcon.roundToPx() }
            val request = if (photoUri != null && imageLoader != null) {
                remember(context, photoLoader, row.lookupUri, photoUri, row.photoId, sizePx) {
                    photoLoader.imageRequest(
                        context = context,
                        lookupUri = row.lookupUri,
                        photoUri = photoUri,
                        photoId = row.photoId,
                        sizePx = sizePx,
                    )
                }
            } else {
                null
            }
            var loaded by remember(request) { mutableStateOf(false) }
            if (!loaded) {
                InitialIconContent(row.name)
            }
            if (imageLoader != null && request != null) {
                AsyncImage(
                    model = request,
                    contentDescription = null,
                    imageLoader = imageLoader,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (loaded) 1f else 0f },
                    onSuccess = { loaded = true },
                    onError = { loaded = false },
                )
            }
        }
    }
}

@Composable
private fun ContactNumber(number: String) {
    Text(
        text = number,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview(widthDp = 360)
@Composable
private fun ContactResultRowPreview() {
    SearchPreviewTheme {
        ContactResultRow(
            row = SearchRow.Contact("content://contacts/1", "Petr Novák", "777 123 456", null),
            highlighted = true,
            onClick = {},
        )
    }
}
