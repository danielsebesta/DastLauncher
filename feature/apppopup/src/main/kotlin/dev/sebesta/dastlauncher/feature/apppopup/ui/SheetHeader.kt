package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.component.StatusTag
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.HeaderTag

@Composable
internal fun SheetHeader(
    header: HeaderModel,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onActivate: (() -> Unit)? = null,
    takeFocus: Boolean = true,
    closeTint: Color = MaterialTheme.colorScheme.onSurface,
    iconGap: Dp = Spacing.Medium,
    icon: (@Composable () -> Unit)? = null,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(header.title, takeFocus) {
        if (takeFocus) focus.requestFocus()
    }
    val openLabel = stringResource(R.string.apppopup_open)
    val profileText = profileWord(header.profile, header.profileLabel)
    val tagTexts = ArrayList<String>(header.tags.size)
    for (tag in header.tags) tagTexts += tag.label()
    val spoken = listOfNotNull(profileText) + tagTexts
    Row(
        modifier = modifier.padding(
            start = Spacing.Large,
            end = if (onClose == null) Spacing.Large else Spacing.Small,
            top = Spacing.Small,
            bottom = Spacing.Small,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val activate = if (onActivate != null) {
            Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onActivate)
        } else {
            Modifier.focusable()
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .then(activate)
                .focusRequester(focus)
                .semantics(mergeDescendants = true) {
                    if (spoken.isNotEmpty()) stateDescription = spoken.joinToString(", ")
                }
                .padding(vertical = Spacing.Small),
            horizontalArrangement = Arrangement.spacedBy(iconGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icon?.invoke()
            HeaderCopy(header = header, profileText = profileText, tagTexts = tagTexts)
        }
        if (onClose != null) {
            IconButton(onClick = onClose, modifier = Modifier.size(Sizes.MinTouchTarget)) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.apppopup_close),
                    tint = closeTint,
                )
            }
        }
    }
}

@Composable
internal fun AppSheetHeader(
    header: HeaderModel,
    onActivate: () -> Unit,
    onAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
    onUninstall: (() -> Unit)? = null,
    onChangeIcon: (() -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(header.title) { focus.requestFocus() }
    val openLabel = stringResource(R.string.apppopup_open)
    val profileText = profileWord(header.profile, header.profileLabel)
    val tagTexts = ArrayList<String>(header.tags.size)
    for (tag in header.tags) tagTexts += tag.label()
    val spoken = listOfNotNull(profileText) + tagTexts
    Row(
        modifier = modifier.padding(
            start = Spacing.Large - AppSheetTokens.HeaderIconInset,
            end = Spacing.Large,
            bottom = Spacing.Small,
        ),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HeaderIcon(header = header, onChangeIcon = onChangeIcon, icon = icon)
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClickLabel = openLabel, role = Role.Button, onClick = onActivate)
                .focusRequester(focus)
                .semantics(mergeDescendants = true) {
                    if (spoken.isNotEmpty()) stateDescription = spoken.joinToString(", ")
                }
                .padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderCopy(
                header = header,
                profileText = profileText,
                tagTexts = tagTexts,
                titleStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
        HeaderActions(onAppInfo = onAppInfo, onUninstall = onUninstall)
    }
}

@Composable
private fun HeaderIcon(header: HeaderModel, onChangeIcon: (() -> Unit)?, icon: (@Composable () -> Unit)?) {
    val changeIcon = stringResource(R.string.apppopup_change_icon)
    val button = if (onChangeIcon == null) {
        Modifier
    } else {
        Modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClick = onChangeIcon)
            .semantics { contentDescription = changeIcon }
    }
    Box(button.size(AppSheetTokens.HeaderAction), contentAlignment = Alignment.Center) {
        Box(Modifier.size(AppSheetTokens.HeaderIcon), contentAlignment = Alignment.Center) {
            if (icon != null) {
                icon()
            } else {
                LetterIcon(label = header.title, profile = header.profile, size = AppSheetTokens.HeaderIcon)
            }
        }
    }
}

@Composable
internal fun HeaderCopy(
    header: HeaderModel,
    profileText: String?,
    tagTexts: List<String>,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle? = null,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall)) {
        Text(
            text = header.title,
            style = titleStyle ?: MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
        val subtitle = header.subtitle
        if (!subtitle.isNullOrBlank() && subtitle != header.title) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (profileText != null || header.tags.isNotEmpty()) {
            HeaderTags(header = header, profileText = profileText, tagTexts = tagTexts)
        }
    }
}

@Composable
private fun HeaderTags(
    header: HeaderModel,
    profileText: String?,
    tagTexts: List<String>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            if (profileText != null) StatusTag(icon = profileIcon(header.profile), text = profileText)
            for (index in header.tags.indices) {
                StatusTag(icon = header.tags[index].icon(), text = tagTexts[index])
            }
        }
    }
}

@Composable
private fun profileWord(profile: ProfileKind, override: String?): String? {
    val given = override?.takeIf { it.isNotBlank() }
    return when (profile) {
        ProfileKind.Personal -> null
        ProfileKind.Private -> given ?: stringResource(R.string.apppopup_tag_private)
        ProfileKind.Work, ProfileKind.Clone -> given ?: stringResource(R.string.apppopup_tag_work)
    }
}

@Composable
private fun profileIcon(profile: ProfileKind): ImageVector = when (profile) {
    ProfileKind.Private -> Icons.Filled.Lock
    ProfileKind.Personal, ProfileKind.Work, ProfileKind.Clone -> Icons.Filled.Work
}

@Composable
private fun HeaderTag.label(): String = when (this) {
    HeaderTag.Paused -> stringResource(R.string.apppopup_tag_paused)
    HeaderTag.Suspended -> stringResource(R.string.apppopup_tag_suspended)
    HeaderTag.Archived -> stringResource(R.string.apppopup_tag_archived)
    HeaderTag.Hidden -> stringResource(R.string.apppopup_tag_hidden)
}

private fun HeaderTag.icon(): ImageVector = when (this) {
    HeaderTag.Paused -> Icons.Filled.Pause
    HeaderTag.Suspended -> Icons.Filled.HourglassEmpty
    HeaderTag.Archived -> Icons.Filled.Archive
    HeaderTag.Hidden -> Icons.Filled.VisibilityOff
}

@Preview
@Composable
private fun AppSheetHeaderPreview() {
    DastLauncherTheme {
        AppSheetHeader(
            header = HeaderModel(title = "Maps", subtitle = "Maps"),
            onActivate = {},
            onAppInfo = {},
            onUninstall = {},
        )
    }
}

@Preview
@Composable
private fun SheetHeaderPreview() {
    DastLauncherTheme {
        SheetHeader(
            header = HeaderModel(
                title = "Pošta",
                subtitle = "Gmail",
                profile = ProfileKind.Work,
                tags = listOf(HeaderTag.Paused),
            ),
            onClose = {},
            onActivate = {},
        )
    }
}
