package dev.sebesta.dastlauncher.data.icons

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import coil3.BitmapImage
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.decode.DataSource
import coil3.request.ImageRequest
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.toShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.symbols.IconGlyphTintPalette
import dev.sebesta.dastlauncher.core.ui.AppIcon as PlainAppIcon

/**
 * The icon of one app, loaded with the loader that [ProvideAppIconLoader] gave and drawn by the plain
 * `core/ui` [PlainAppIcon]. This is the wiring half of that pair: it asks the loader what the icon is, builds its
 * Coil request and resolves its picture, so the seven call sites in `app`, `feature/home` and `feature/search`
 * only hand it an entry. Without a loader, as in a test or a preview that does not need real icons, the plain icon
 * draws the app's first letter. While the loader's themed switch is on, the icon is asked for in
 * [IconStyle.Monochrome] and falls back to colour for an app with no glyph, so the switch applies at once.
 *
 * @param badge drawn over the bottom end corner, typically a profile badge.
 * @param desaturated draws the icon in greyscale at the suspended opacity, as for an app the system has paused.
 */
@Composable
fun AppIcon(
    id: AppEntryId,
    label: String,
    modifier: Modifier = Modifier,
    shape: AppIconShape = LocalAppIconShape.current,
    size: Dp = Sizes.AppIcon,
    badge: (@Composable () -> Unit)? = null,
    desaturated: Boolean = false,
) {
    val loader = LocalAppIconLoader.current
    if (loader == null) {
        PlainAppIcon(
            label = label,
            modifier = modifier,
            shape = shape,
            size = size,
            badge = badge,
            desaturated = desaturated,
            showLetter = true,
        )
    } else {
        LoadedAppIcon(loader, id, label, shape, size, modifier, badge, desaturated)
    }
}

/** A glyph the screen tints and puts on the tonal plate: a monochrome layer, a bundled symbol or a monogram. */
private fun AppIconKind?.isGlyph(): Boolean =
    this == AppIconKind.Monochrome || this == AppIconKind.Symbol || this == AppIconKind.Monogram

/** What the system said about an icon: null for an icon that cannot be loaded, and the style it was asked in. */
private class KindAnswer(val kind: AppIconKind?, val style: IconStyle)

/**
 * The last picture an icon showed. When the loader forgets its icons (a pack refresh, any app updated, a new
 * wallpaper) every row asks again; the row keeps drawing this until the new picture is ready and then swaps it in
 * without a fade, so the list does not blink through placeholders. Held in composition memory only.
 */
private class ShownIcon(val bitmap: ImageBitmap, val legacy: Boolean, val themed: Boolean)

/** Where a row keeps its [ShownIcon]: a plain reference, because showing a picture must not recompose the row. */
private class ShownIconSlot {
    var icon: ShownIcon? = null
}

@Composable
private fun LoadedAppIcon(
    loader: AppIconLoader,
    id: AppEntryId,
    label: String,
    shape: AppIconShape,
    size: Dp,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
    desaturated: Boolean = false,
) {
    val revision by loader.revision.collectAsState()
    val themedIcons by loader.themedIcons.collectAsState()
    val requestedStyle = if (themedIcons) IconStyle.Monochrome else IconStyle.Colour
    val initialAnswer = remember(id, loader, revision, requestedStyle) {
        loader.cachedKindOf(id, requestedStyle)?.let { KindAnswer(it, requestedStyle) }
    }
    val answer by produceState(initialValue = initialAnswer, id, loader, revision, requestedStyle) {
        val cached = loader.cachedKindOf(id, requestedStyle)?.let { KindAnswer(it, requestedStyle) }
        value = cached ?: kindAnswer(loader, id, requestedStyle)
    }
    val shown = remember(id, shape, size, requestedStyle) { ShownIconSlot() }
    val kind = answer?.kind
    val stale = shown.icon
    when {
        answer == null -> PlainAppIcon(
            label = label,
            modifier = modifier,
            shape = shape,
            size = size,
            badge = badge,
            desaturated = desaturated,
            legacy = stale?.legacy ?: false,
            themed = stale?.themed ?: false,
        ) {
            if (stale != null) {
                Image(bitmap = stale.bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
            } else {
                TonalMonogramPlaceholder(label = label, shape = shape)
            }
        }

        kind == null -> PlainAppIcon(
            label = label,
            modifier = modifier,
            shape = shape,
            size = size,
            badge = badge,
            desaturated = desaturated,
            showLetter = true,
        )

        else -> IconImage(
            loader = loader,
            id = id,
            revision = revision,
            label = label,
            shape = shape,
            size = size,
            modifier = modifier,
            badge = badge,
            desaturated = desaturated,
            legacy = kind == AppIconKind.Legacy,
            themed = kind.isGlyph(),
            style = answer?.style ?: requestedStyle,
            stale = stale,
            onShow = { shown.icon = it },
        )
    }
}

private enum class IconLoadPhase {
    Loading,
    LoadedFromMemory,
    LoadedFromAsync,
    Failed,
}

@Composable
private fun TonalMonogramPlaceholder(label: String, shape: AppIconShape, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape.toShape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label.take(1).uppercase(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

/**
 * The kind of [id] in [requestedStyle], or in colour when themed icons are asked for but this app has no glyph to
 * give: a mixed list keeps its normal icon, unchanged (icon packs spec rule 40).
 */
private suspend fun kindAnswer(loader: AppIconLoader, id: AppEntryId, requestedStyle: IconStyle): KindAnswer {
    val kind = loader.kindOf(id, requestedStyle)
    if (requestedStyle != IconStyle.Monochrome || kind != null) {
        return KindAnswer(kind, requestedStyle)
    }
    return KindAnswer(loader.kindOf(id, IconStyle.Colour), IconStyle.Colour)
}

@Composable
private fun IconImage(
    loader: AppIconLoader,
    id: AppEntryId,
    revision: Int,
    label: String,
    shape: AppIconShape,
    size: Dp,
    modifier: Modifier = Modifier,
    badge: (@Composable () -> Unit)? = null,
    desaturated: Boolean = false,
    legacy: Boolean = false,
    themed: Boolean = false,
    style: IconStyle = IconStyle.Colour,
    stale: ShownIcon? = null,
    onShow: (ShownIcon) -> Unit = {},
) {
    val context = LocalContext.current
    val sizePx = with(LocalDensity.current) { size.roundToPx().coerceIn(1, IconRequest.MAX_SIZE_PX) }
    val privateProfileSerial by loader.privateProfileSerial.collectAsState()
    val mask = if (shape == AppIconShape.System) IconMask.System else IconMask.None
    val scheme = MaterialTheme.colorScheme
    val palette = remember(scheme) {
        IconGlyphTintPalette.fromCompose(
            onPrimaryContainer = scheme.onPrimaryContainer,
            onSecondaryContainer = scheme.onSecondaryContainer,
            onTertiaryContainer = scheme.onTertiaryContainer,
            onSurfaceVariant = scheme.onSurfaceVariant,
        )
    }
    val request = remember(context, id, revision, privateProfileSerial, mask, style, palette, shape, sizePx) {
        iconImageRequest(context, id, revision, privateProfileSerial, mask, style, palette, shape)
            .newBuilder().size(sizePx, sizePx).build()
    }
    val cachedBitmap = remember(request) { loader.cachedBitmap(id, sizePx, shape, style, palette)?.asImageBitmap() }
    var loadPhase by remember(request) {
        mutableStateOf(if (cachedBitmap == null) IconLoadPhase.Loading else IconLoadPhase.LoadedFromMemory)
    }
    if (cachedBitmap != null) SideEffect { onShow(ShownIcon(cachedBitmap, legacy, themed)) }
    // A provider, not a value: the fade is read in the icon's graphics layer (draw phase), so a fade frame
    // redraws the icon instead of recomposing this whole subtree.
    val iconAlpha = rememberIconAlpha(request, loadPhase)
    // The placeholder only cares whether the fade is still running; derived state flips once, at the end.
    val fadeRunning by remember(iconAlpha) { derivedStateOf { iconAlpha() < 1f } }
    PlainAppIcon(
        label = label,
        modifier = modifier,
        shape = shape,
        size = size,
        badge = badge,
        desaturated = desaturated,
        legacy = legacy,
        themed = themed,
        showLetter = loadPhase == IconLoadPhase.Failed,
    ) {
        Box(Modifier.fillMaxSize()) {
            // A reload keeps the picture the row already showed. Otherwise themed glyphs already sit on
            // ThemedGlyph's secondaryContainer plate, and non-themed icons get a calm monogram placeholder at the
            // exact size until the bitmap finishes fading in.
            if (stale != null && loadPhase == IconLoadPhase.Loading) {
                Image(bitmap = stale.bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
            } else if (!themed && loadPhase != IconLoadPhase.Failed && fadeRunning) {
                TonalMonogramPlaceholder(label = label, shape = shape)
            }
            IconBitmapContent(
                cachedBitmap,
                request,
                loader.imageLoader,
                iconAlpha,
                onSuccess = { dataSource, bitmap ->
                    bitmap?.let { onShow(ShownIcon(it, legacy, themed)) }
                    loadPhase = if (dataSource == DataSource.MEMORY_CACHE || stale != null) {
                        IconLoadPhase.LoadedFromMemory
                    } else {
                        IconLoadPhase.LoadedFromAsync
                    }
                },
                onError = { loadPhase = IconLoadPhase.Failed },
            )
        }
    }
}

@Composable
private fun IconBitmapContent(
    cachedBitmap: ImageBitmap?,
    request: ImageRequest,
    imageLoader: ImageLoader,
    alpha: () -> Float,
    onSuccess: (DataSource, ImageBitmap?) -> Unit,
    onError: () -> Unit,
) {
    if (cachedBitmap != null) {
        Image(bitmap = cachedBitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
    } else {
        AsyncImage(
            model = request,
            contentDescription = null,
            imageLoader = imageLoader,
            modifier = Modifier.fillMaxSize().graphicsLayer { this.alpha = alpha() },
            onSuccess = { success ->
                val bitmap = (success.result.image as? BitmapImage)?.bitmap?.asImageBitmap()
                onSuccess(success.result.dataSource, bitmap)
            },
            onError = { onError() },
        )
    }
}

/**
 * The icon's fade-in opacity as a provider to read while drawing. Returning the value would read the
 * animatable in composition and recompose the icon on every fade frame.
 */
@Composable
private fun rememberIconAlpha(request: Any, loadPhase: IconLoadPhase): () -> Float {
    val reducedMotion = DastTheme.reducedMotion
    val fadeSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val fadeAlpha = remember(request) { Animatable(0f) }
    LaunchedEffect(request, loadPhase, reducedMotion) {
        if (loadPhase == IconLoadPhase.LoadedFromAsync) {
            if (reducedMotion) {
                fadeAlpha.snapTo(1f)
            } else {
                fadeAlpha.animateTo(1f, fadeSpec)
            }
        }
    }
    return remember(loadPhase, reducedMotion, fadeAlpha) {
        {
            when (loadPhase) {
                IconLoadPhase.Loading, IconLoadPhase.Failed -> 0f
                IconLoadPhase.LoadedFromMemory -> 1f
                IconLoadPhase.LoadedFromAsync -> if (reducedMotion) 1f else fadeAlpha.value
            }
        }
    }
}

private val PreviewId = AppEntryId("preview.maps", "Main", profileSerial = 0)

@Preview
@Composable
private fun AppIconLoadedPreview() {
    val loader = PreviewAppIconLoader(LocalContext.current)
    DastLauncherTheme {
        ProvideAppIconLoader(loader) { AppIcon(id = PreviewId, label = "Maps", shape = AppIconShape.RoundedSquare) }
    }
}
