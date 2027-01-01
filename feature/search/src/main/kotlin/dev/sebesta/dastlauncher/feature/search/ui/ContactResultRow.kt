package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.component.AppRow
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.greyInMonochrome
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.data.search.typed.TypedValue
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@Composable
internal fun ContactResultRow(
    row: SearchRow.Contact,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    photoLoader: ContactPhotoLoader? = null,
    onPhoneAction: (ActionChip.Typed) -> Unit = {},
) {
    val number = row.number?.takeIf { it.any(Char::isDigit) }
    val stack = LocalDensity.current.fontScale >= SearchLayout.LARGE_FONT_SCALE
    val act: (TypedAction) -> Unit = { action ->
        if (number != null) onPhoneAction(ActionChip.Typed(action, TypedValue.PhoneNumber(number)))
    }
    AppRow(
        label = row.name,
        onClick = onClick,
        icon = { ContactIcon(row = row, photoLoader = photoLoader) },
        modifier = modifier.highlightedIf(highlighted),
        preview = number?.let { phone ->
            {
                ContactNumber(phone)
                if (stack) ContactActions(row.name, act)
            }
        },
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.RowContentPadding,
        trailing = {
            if (number != null && !stack) ContactActions(row.name, act)
            if (highlighted) BestMatchMark()
        },
        customActions = if (number != null) contactAccessibilityActions(act) else emptyList(),
    )
}

@Composable
private fun contactAccessibilityActions(onAction: (TypedAction) -> Unit) = listOf(
    CustomAccessibilityAction(stringResource(R.string.search_chip_call)) {
        onAction(TypedAction.Call)
        true
    },
    CustomAccessibilityAction(stringResource(R.string.search_chip_message)) {
        onAction(TypedAction.Message)
        true
    },
)

@Composable
private fun ContactActions(name: String, onAction: (TypedAction) -> Unit) {
    val call = stringResource(R.string.search_chip_call)
    val message = stringResource(R.string.search_chip_message)
    Row(modifier = Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onAction(TypedAction.Call) },
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_call),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = stringResource(R.string.search_contact_action, call, name),
            )
        }
        IconButton(
            onClick = { onAction(TypedAction.Message) },
            modifier = Modifier.size(Sizes.MinTouchTarget),
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_message),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = stringResource(R.string.search_contact_action, message, name),
            )
        }
    }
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
                        .greyInMonochrome()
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
        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
