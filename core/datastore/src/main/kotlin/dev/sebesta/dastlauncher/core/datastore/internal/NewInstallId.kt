package dev.sebesta.dastlauncher.core.datastore.internal

import java.util.UUID

/**
 * A random 128-bit ID. [UUID.randomUUID] draws on a cryptographically strong source, which settings rule 66 asks
 * for.
 */
internal fun newInstallId(): String = UUID.randomUUID().toString()
