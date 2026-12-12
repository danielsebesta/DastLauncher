package dev.sebesta.dastlauncher.core.designsystem.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.preview.PreviewTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/** Every [ComponentSpecimens] entry, once in the light theme and once in the dark one. */
@Composable
internal fun CatalogScreen() {
    PreviewTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            LazyColumn(
                modifier = Modifier.safeDrawingPadding(),
                contentPadding = PaddingValues(vertical = Spacing.Large),
            ) {
                items(ComponentSpecimens, key = { it.name }) { specimen -> SpecimenCard(specimen) }
            }
        }
    }
}

@Composable
private fun SpecimenCard(specimen: ComponentSpecimen) {
    Column(modifier = Modifier.padding(bottom = Spacing.ExtraLarge)) {
        Text(
            text = specimen.name,
            modifier = Modifier.padding(horizontal = Spacing.Large).semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        ThemedSpecimen(label = stringResource(R.string.designsystem_catalog_light), darkTheme = false, specimen)
        ThemedSpecimen(label = stringResource(R.string.designsystem_catalog_dark), darkTheme = true, specimen)
    }
}

@Composable
private fun ThemedSpecimen(label: String, darkTheme: Boolean, specimen: ComponentSpecimen) {
    Text(
        text = label,
        modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        style = MaterialTheme.typography.labelMedium,
    )
    PreviewTheme(darkTheme = darkTheme) {
        Column { specimen.content() }
    }
}
