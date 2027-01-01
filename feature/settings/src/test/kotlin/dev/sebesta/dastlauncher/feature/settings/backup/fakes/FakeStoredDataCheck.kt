package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.core.datastore.StoredDataCheck
import java.io.IOException

internal class FakeStoredDataCheck : StoredDataCheck {
    var readable = true

    override suspend fun requireReadable() {
        if (!readable) throw IOException("unreadable")
    }
}
