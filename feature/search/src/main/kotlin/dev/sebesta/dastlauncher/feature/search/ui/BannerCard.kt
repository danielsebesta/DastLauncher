package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The card that stands in for a block whose source needs the user's say: grant it, or turn the source off. Once the
 * system stops showing its own permission dialog, [blocked] turns the card into a pointer to this app's settings page,
 * which is the only place the permission can still be granted (spec section 3).
 */
@Composable
internal fun BannerCard(
    banner: SearchBanner,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    blocked: Boolean = false,
) {
    InlineBanner(
        message = stringResource(if (blocked) banner.blockedMessageRes() else banner.messageRes()),
        confirmLabel = stringResource(
            when {
                blocked -> R.string.search_banner_open_settings
                banner.action == SearchBanner.Action.Allow -> R.string.search_banner_allow
                else -> R.string.search_banner_set_home
            },
        ),
        onConfirm = onConfirm,
        dismissLabel = stringResource(R.string.search_banner_turn_off),
        onDismiss = onDismiss,
        modifier = modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        title = stringResource(banner.source.labelRes()),
    )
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
