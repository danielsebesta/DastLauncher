package dev.sebesta.dastlauncher.core.datastore

import android.content.Context
import dev.sebesta.dastlauncher.core.datastore.internal.StoredInstallIdGuard

/**
 * Runs the install-ID check for this process (settings rules 66–68).
 *
 * Call it first in [android.app.Application.onCreate], before `super`: Hilt builds the graph in `super.onCreate` and
 * the graph opens the settings store and the database, which must happen only after the check. It reads two small
 * values and needs no permission, no network and no user action.
 */
fun checkInstallIdOnStartup(context: Context): InstallState = StoredInstallIdGuard(context).check()
