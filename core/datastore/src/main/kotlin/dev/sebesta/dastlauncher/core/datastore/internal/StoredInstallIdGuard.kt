package dev.sebesta.dastlauncher.core.datastore.internal

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.datastore.InstallIdGuard
import dev.sebesta.dastlauncher.core.datastore.InstallState
import kotlinx.coroutines.runBlocking
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class StoredInstallIdGuard @Inject constructor(
    @ApplicationContext context: Context,
    registry: InstallResetRegistry,
) : InstallIdGuard {
    private val check = InstallIdCheck(
        reference = InstallIdFile(context.noBackupFilesDir),
        settings = DataStoreInstallId(context.settingsStore),
        storedData = StoredData(
            directories = listOf(
                context.filesDir,
                context.cacheDir,
                context.noBackupFilesDir,
                // The platform keeps databases in databases/ beside files/. Context.getDatabasePath() wants a name
                // and no database exists yet.
                File(context.applicationInfo.dataDir, "databases"),
            ),
            kept = settingsStoreFile(context),
        ),
        registry = registry,
    )

    override fun check(): InstallState = runBlocking { check.run() }
}
