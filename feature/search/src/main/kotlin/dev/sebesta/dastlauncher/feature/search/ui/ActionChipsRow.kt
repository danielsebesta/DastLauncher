package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.search.typed.TypedAction
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * What a typed phone number, email address or URL offers, then one web search per engine. The chips scroll sideways
 * at large font scales rather than wrapping (section 5).
 */
@Composable
internal fun ActionChipsRow(
    chips: List<ActionChip>,
    bestMatchKey: String?,
    onClick: (ActionChip) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = Spacing.Large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        items(chips, key = { it.key }) { chip ->
            ActionChip(chip = chip, highlighted = chip.key == bestMatchKey, onClick = { onClick(chip) })
        }
    }
}

@Composable
private fun ActionChip(chip: ActionChip, highlighted: Boolean, onClick: () -> Unit) {
    val description = (chip as? ActionChip.Web)?.let {
        stringResource(R.string.search_chip_web_description, it.engineName)
    }
    AssistChip(
        onClick = onClick,
        label = { Text(text = chip.label()) },
        modifier = if (description == null) Modifier else Modifier.semantics { contentDescription = description },
        leadingIcon = when {
            highlighted -> ({ BestMatchMark(modifier = Modifier.size(AssistChipDefaults.IconSize)) })

            // A web chip hands the text to an engine: the magnifier sets it apart from the filter chips.
            chip is ActionChip.Web -> ({ WebSearchMark() })

            else -> null
        },
        shape = SearchChipDefaults.shape,
        colors = SearchChipDefaults.actionColors(highlighted),
        border = null,
    )
}

@Composable
private fun WebSearchMark() {
    Icon(
        painter = painterResource(R.drawable.search_ic_web),
        contentDescription = null,
        modifier = Modifier.size(AssistChipDefaults.IconSize),
    )
}

@Composable
private fun ActionChip.label(): String = when (this) {
    is ActionChip.Web -> engineName

    is ActionChip.Typed -> stringResource(
        when (action) {
            TypedAction.Call -> R.string.search_chip_call
            TypedAction.Message -> R.string.search_chip_message
            TypedAction.AddContact -> R.string.search_chip_add_contact
            TypedAction.Email -> R.string.search_chip_email
            TypedAction.Open -> R.string.search_chip_open
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun ActionChipsRowPreview() {
    SearchPreviewTheme {
        val phone = SearchPreviewData.phoneNumber
        ActionChipsRow(chips = phone.chips, bestMatchKey = phone.bestMatchKey, onClick = {})
    }
}
