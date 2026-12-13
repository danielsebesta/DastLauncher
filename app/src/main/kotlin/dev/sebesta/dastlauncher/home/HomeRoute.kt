package dev.sebesta.dastlauncher.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import dev.sebesta.dastlauncher.feature.glance.GlanceRoute
import dev.sebesta.dastlauncher.feature.search.SearchRoute
import dev.sebesta.dastlauncher.feature.widgets.rememberHomeWidgets
import dev.sebesta.dastlauncher.icons.ProvideLauncherIcons
import dev.sebesta.dastlauncher.feature.home.HomeRoute as FeatureHomeRoute

/**
 * The home surface with the icon loader every row draws with, and search above it. It shows whether or not
 * DastLauncher holds the home role; the role only changes what home offers (onboarding spec rules 5, 9 and 10).
 */
@Composable
fun HomeRoute(modifier: Modifier = Modifier) {
    ProvideLauncherIcons {
        val widgets = rememberHomeWidgets()
        Box(modifier.fillMaxSize()) {
            HomeWithSearch(
                home = { onOpenSearch, covered, homeModifier ->
                    FeatureHomeRoute(
                        onOpenSearch = { onOpenSearch("") },
                        modifier = homeModifier,
                        covered = covered,
                        header = { GlanceRoute() },
                        onAddWidget = widgets.openPicker,
                        widget = { slot -> widgets.Slot(slot) },
                    )
                },
                search = { initialText, onClose -> SearchRoute(onClose = onClose, initialText = initialText) },
            )
            widgets.Messages(Modifier.align(Alignment.BottomCenter).safeDrawingPadding())
        }
    }
}
