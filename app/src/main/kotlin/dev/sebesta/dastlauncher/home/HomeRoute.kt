package dev.sebesta.dastlauncher.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import dev.sebesta.dastlauncher.core.ui.ProvideAppIconLoader
import dev.sebesta.dastlauncher.feature.glance.GlanceRoute
import dev.sebesta.dastlauncher.feature.search.SearchRoute
import dev.sebesta.dastlauncher.icons.IconsViewModel
import dev.sebesta.dastlauncher.feature.home.HomeRoute as FeatureHomeRoute

/**
 * The home surface with the icon loader every row draws with, and search above it. It shows whether or not
 * DastLauncher holds the home role; the role only changes what home offers (onboarding spec rules 5, 9 and 10).
 */
@Composable
fun HomeRoute(modifier: Modifier = Modifier, icons: IconsViewModel = hiltViewModel()) {
    ProvideAppIconLoader(icons.loader) {
        HomeWithSearch(
            home = { onOpenSearch, covered, homeModifier ->
                FeatureHomeRoute(
                    onOpenSearch = { onOpenSearch("") },
                    modifier = homeModifier,
                    covered = covered,
                    header = { GlanceRoute() },
                )
            },
            search = { initialText, onClose -> SearchRoute(onClose = onClose, initialText = initialText) },
            modifier = modifier,
        )
    }
}
