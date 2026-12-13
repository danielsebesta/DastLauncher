package dev.sebesta.dastlauncher.data.icons

import kotlinx.coroutines.runBlocking

internal fun IconPackSource.refreshNow() = runBlocking { refreshCatalog() }
