package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The card that stands in for a block whose source needs the user's say: grant it, or turn the source off. Once the
 * system stops showing its own permission dialog, [blocked] turns the card into a pointer to this app's settings page,
 * which is the only place the permission can still be granted (spec section 3).
 *
 * It is a quiet outlined card, one block high, so a missing permission never outweighs the results around it (polish
 * audit S5): the source and the reason on the start side, both actions on the end side. At large font scales the
 * actions move under the text instead of squeezing it. TalkBack reads the card as one group with its two buttons.
 *
 * With [compact] (the keyboard is up) at a large font scale the card drops its reason line, which would otherwise
 * fill the little room left and push the best match out of view; TalkBack still reads the reason with the title,
 * and the full card is back as soon as the keyboard closes.
 */
@Composable
internal fun BannerCard(
    banner: SearchBanner,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    blocked: Boolean = false,
    compact: Boolean = false,
) {
    val message = stringResource(if (blocked) banner.blockedMessageRes() else banner.messageRes())
    val confirmLabel = stringResource(
        when {
            blocked -> R.string.search_banner_open_settings
            banner.action == SearchBanner.Action.Allow -> R.string.search_banner_allow
            else -> R.string.search_banner_set_home
        },
    )
    val stacked = LocalDensity.current.fontScale >= SearchLayout.LARGE_FONT_SCALE
    val brief = stacked && compact
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.ExtraSmall)
            .semantics { isTraversalGroup = true },
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(Sizes.Stroke, MaterialTheme.colorScheme.outlineVariant),
    ) {
        val text = @Composable { textModifier: Modifier ->
            BannerText(
                title = stringResource(banner.source.labelRes()),
                message = message,
                modifier = textModifier,
                showMessage = !brief,
            )
        }
        val actions = @Composable {
            TextButton(onClick = onDismiss) { Text(text = stringResource(R.string.search_banner_turn_off)) }
            TextButton(onClick = onConfirm) { Text(text = confirmLabel) }
        }
        if (stacked) {
            Column(modifier = Modifier.padding(start = Spacing.Medium, end = Spacing.ExtraSmall)) {
                text(Modifier.padding(top = Spacing.Small))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall, Alignment.End),
                ) { actions() }
            }
        } else {
            Row(
                modifier = Modifier.padding(start = Spacing.Medium, end = Spacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                text(Modifier.weight(1f).padding(vertical = Spacing.Small))
                actions()
            }
        }
    }
}

@Composable
private fun BannerText(title: String, message: String, modifier: Modifier = Modifier, showMessage: Boolean = true) {
    val spoken = stringResource(R.string.search_banner_brief_description, title, message)
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.SegmentedGap)) {
        Text(
            text = title,
            modifier = if (showMessage) Modifier else Modifier.semantics { contentDescription = spoken },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (showMessage) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun SearchBanner.blockedMessageRes(): Int = when (this) {
    SearchBanner.Contacts -> R.string.search_banner_contacts_blocked
    SearchBanner.Shortcuts, SearchBanner.Calendar, SearchBanner.Files -> messageRes()
}

private fun SearchBanner.messageRes(): Int = when (this) {
    SearchBanner.Shortcuts -> R.string.search_banner_shortcuts
    SearchBanner.Contacts -> R.string.search_banner_contacts
    SearchBanner.Calendar -> R.string.search_banner_calendar
    SearchBanner.Files -> R.string.search_banner_files
}

@Preview(widthDp = 360)
@Composable
private fun BannerCardPreview() {
    SearchPreviewTheme { BannerCard(banner = SearchBanner.Contacts, onConfirm = {}, onDismiss = {}) }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun BannerCardCompactPreview() {
    SearchPreviewTheme { BannerCard(banner = SearchBanner.Contacts, onConfirm = {}, onDismiss = {}, compact = true) }
}
