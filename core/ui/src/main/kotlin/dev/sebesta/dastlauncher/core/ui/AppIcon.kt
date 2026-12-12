package dev.sebesta.dastlauncher.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.core.designsystem.component.AppIconContainer
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIconKind
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import dev.sebesta.dastlauncher.data.icons.PreviewAppIconLoader

private const val REVISION_KEY = "iconRevision"

/**
 * The icon of one app, in the user's [shape]. It draws with the loader that [ProvideAppIconLoader] gave; a legacy
 * icon, which cannot be clipped to a shape, sits on a plate. Decorative: the row that shows it carries the name.
 *
 * The container stays empty while the system is asked, and shows the first letter of [label] when the app has no icon
 * to give (it was removed, or its profile is locked).
 *
 * @param badge drawn over the bottom end corner, typically a profile badge.
 */
@Composable
fun AppIcon(
    id: AppEntryId,
    label: String,
    shape: AppIconShape,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.AppIcon,
    badge: (@Composable () -> Unit)? = null,
) {
    val loader = LocalAppIconLoader.current
    if (loader == null) {
        AppIconContainer(shape = shape, modifier = modifier, size = size, badge = badge) { LetterIcon(label) }
    } else {
        LoadedAppIcon(loader, id, label, shape, size, modifier, badge)
    }
}

/** What the system said about an icon: null for an icon that cannot be loaded. */
private class KindAnswer(val kind: AppIconKind?)

@Composable
private fun LoadedAppIcon(
    loader: AppIconLoader,
    id: AppEntryId,
    label: String,
    shape: AppIconShape,
    size: Dp,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)?,
) {
    val revision by loader.revision.collectAsState()
    val answer by produceState<KindAnswer?>(initialValue = null, id, loader, revision) {
        value = KindAnswer(loader.kindOf(id))
    }
    val kind = answer?.kind
    AppIconContainer(
        shape = shape,
        modifier = modifier,
        plate = kind == AppIconKind.Legacy,
        size = size,
        badge = badge,
    ) {
        when {
            answer == null -> Unit
            kind == null -> LetterIcon(label)
            else -> IconImage(loader, id, revision, label)
        }
    }
}

@Composable
private fun IconImage(loader: AppIconLoader, id: AppEntryId, revision: Int, label: String) {
    val context = LocalContext.current
    // The revision is part of the cache key, so an icon that is already on screen is asked for again after an update.
    val request = remember(context, id, revision) {
        ImageRequest.Builder(context).data(id).memoryCacheKeyExtra(REVISION_KEY, revision.toString()).build()
    }
    var failed by remember(request) { mutableStateOf(false) }
    AsyncImage(
        model = request,
        contentDescription = null,
        imageLoader = loader.imageLoader,
        modifier = Modifier.fillMaxSize(),
        onError = { failed = true },
    )
    if (failed) LetterIcon(label)
}

@Composable
private fun LetterIcon(label: String) {
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

private val PreviewId = AppEntryId("preview.maps", "Main", profileSerial = 0)

@Preview
@Composable
private fun AppIconLetterPreview() {
    DastLauncherTheme { AppIcon(id = PreviewId, label = "Maps", shape = AppIconShape.Circle) }
}

@Preview
@Composable
private fun AppIconLoadedPreview() {
    val loader = PreviewAppIconLoader(LocalContext.current)
    DastLauncherTheme {
        ProvideAppIconLoader(loader) { AppIcon(id = PreviewId, label = "Maps", shape = AppIconShape.RoundedSquare) }
    }
}
