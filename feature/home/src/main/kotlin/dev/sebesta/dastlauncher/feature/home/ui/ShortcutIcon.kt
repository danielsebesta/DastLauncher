package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.shape.LocalAppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.AppIcon
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.data.icons.AppIcon as LoadedAppIcon

@Composable
internal fun ShortcutIcon(
    shortcut: HomeShortcut,
    load: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    place: IconPlace?,
    modifier: Modifier = Modifier,
    size: Dp = DastTheme.listDensity.iconSize,
    shape: AppIconShape = LocalAppIconShape.current,
    corner: ShortcutIconCorner = ShortcutIconCorner.Profile,
) {
    val placed = if (place == null) modifier else modifier.launchIcon(shortcut.stableKey, place)
    val origin = shortcut.originEntryId.takeIf { corner == ShortcutIconCorner.Origin && !shortcut.hasProfileBadge }
    if (origin != null && DastTheme.monochrome) {
        Box(modifier = placed) {
            ShortcutImage(shortcut, load, shape, size, badge = null, Modifier.leavesRoomForOrigin(size))
            OriginAppBadge(
                id = origin,
                label = shortcut.originLabel.orEmpty(),
                iconSize = size,
                modifier = Modifier.align(Alignment.BottomEnd),
                dimmed = shortcut.isDimmed,
            )
        }
    } else {
        ShortcutImage(shortcut, load, shape, size, shortcut.cornerBadge(corner, size), placed)
    }
}

@Composable
private fun ShortcutImage(
    shortcut: HomeShortcut,
    load: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    shape: AppIconShape,
    size: Dp,
    badge: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val customIconId = shortcut.customIconEntryId
    if (customIconId != null) {
        LoadedAppIcon(
            id = customIconId,
            label = shortcut.label,
            modifier = modifier,
            shape = shape,
            size = size,
            badge = badge,
            desaturated = shortcut.isDimmed,
        )
        return
    }
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val icon by produceState<ShortcutRowIcon?>(null, shortcut.key, load, sizePx) {
        value = load?.invoke(shortcut, sizePx)
    }
    val shown = icon
    AppIcon(
        label = shortcut.label,
        modifier = modifier,
        shape = shape,
        size = size,
        badge = badge,
        desaturated = shortcut.isDimmed,
        legacy = shown?.needsPlate == true,
        themed = shown?.themed == true,
        maskable = shown?.maskable == true,
        showLetter = shown == null,
        icon = shown?.let { { ShortcutPictureImage(it) } },
    )
}

@Composable
private fun ShortcutPictureImage(icon: ShortcutRowIcon) {
    Image(bitmap = icon.bitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit)
}

private val HomeShortcut.hasProfileBadge: Boolean
    get() = profileKind == ProfileKind.Work || profileKind == ProfileKind.Clone

private fun HomeShortcut.cornerBadge(corner: ShortcutIconCorner, size: Dp): (@Composable () -> Unit)? {
    val origin = originEntryId
    return when {
        corner == ShortcutIconCorner.Empty -> null

        hasProfileBadge -> {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        }

        corner == ShortcutIconCorner.Origin && origin != null -> {
            { OriginAppBadge(id = origin, label = originLabel.orEmpty(), iconSize = size) }
        }

        else -> null
    }
}

@Preview
@Composable
private fun ShortcutIconPreview() {
    DastLauncherTheme {
        ShortcutIcon(
            shortcut = PreviewData.previewShortcut,
            load = null,
            place = null,
            corner = ShortcutIconCorner.Origin,
        )
    }
}
