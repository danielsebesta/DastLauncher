package dev.sebesta.dastlauncher.feature.home.returning

import android.view.SurfaceControl
import dev.sebesta.dastlauncher.core.ui.launch.LandingSpot

internal interface IconCarrier {
    suspend fun carry(spot: LandingSpot, whileDrawn: suspend (SurfaceControl) -> Unit)
}
