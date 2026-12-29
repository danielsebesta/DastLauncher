package dev.sebesta.dastlauncher.feature.settings.iconcoverage

import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BrokenImage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.data.icons.coverage.IconReplacementImage
import dev.sebesta.dastlauncher.data.icons.picker.IconPickerItem

@Composable
internal fun IconReplacementCell(
    icon: IconPickerItem.PackDrawable,
    decoded: LruCache<String, IconReplacementImage>,
    onChoose: () -> Unit,
    loadImage: IconReplacementLoader,
    modifier: Modifier = Modifier,
) {
    val picture = rememberCellPicture(icon, decoded, loadImage)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = picture is CellPicture.Decoded, role = Role.Button, onClick = onChoose)
            .semantics { contentDescription = icon.label }
            .padding(Spacing.Small),
        contentAlignment = Alignment.Center,
    ) {
        when (picture) {
            CellPicture.Loading -> Box(
                Modifier
                    .size(Sizes.AppIconLarge)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium),
            )

            CellPicture.Broken -> Box(Modifier.size(Sizes.AppIconLarge), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.BrokenImage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            is CellPicture.Decoded -> DecodedIcon(icon.label, picture.image)
        }
    }
}

@Composable
private fun DecodedIcon(label: String, image: IconReplacementImage) {
    val bitmap = remember(image) { image.bitmap.asImageBitmap() }
    AppIcon(label = label, size = Sizes.AppIconLarge, themed = image.themed) {
        Image(bitmap = bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun rememberCellPicture(
    icon: IconPickerItem.PackDrawable,
    decoded: LruCache<String, IconReplacementImage>,
    loadImage: IconReplacementLoader,
): CellPicture {
    val currentLoad by rememberUpdatedState(loadImage)
    val shape = LocalAppIconShape.current
    val sizePx = with(LocalDensity.current) { Sizes.AppIconLarge.roundToPx() }
    val cacheKey = "${icon.key}@$sizePx/$shape"
    val known = remember(cacheKey) { decoded.get(cacheKey)?.let(CellPicture::Decoded) }
    val picture by produceState(initialValue = known ?: CellPicture.Loading, cacheKey) {
        value = known ?: CellPicture.Loading
        if (known == null) {
            val image = currentLoad(icon, sizePx, shape)
            image?.let { decoded.put(cacheKey, it) }
            value = image?.let(CellPicture::Decoded) ?: CellPicture.Broken
        }
    }
    return picture
}

private sealed interface CellPicture {
    data object Loading : CellPicture

    data object Broken : CellPicture

    data class Decoded(val image: IconReplacementImage) : CellPicture
}

@Preview
@Composable
private fun IconReplacementCellPreview() {
    DastLauncherTheme {
        IconReplacementCell(
            icon = IconCoveragePreviewData.icon("mail_outline"),
            decoded = remember { LruCache(1) },
            onChoose = {},
            loadImage = { _, _, _ -> null },
        )
    }
}
