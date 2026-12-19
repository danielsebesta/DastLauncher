package dev.sebesta.dastlauncher.core.datastore.internal

import java.util.UUID

internal fun newInstallId(): String = UUID.randomUUID().toString()
