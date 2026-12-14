package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.data.search.typed.BangParser
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.search.R

/** Brand names stay as shipped. None and the system action are translated. */
@Composable
internal fun searchEngineLabel(engineId: String): String {
    val engine = WebEngine.byId(engineId)
    return when {
        engine == WebEngine.None -> stringResource(R.string.search_engine_none)
        engine == null -> BangParser.siteName(engineId) ?: engineId
        engine.address == null -> stringResource(R.string.search_engine_system)
        else -> engine.name
    }
}
