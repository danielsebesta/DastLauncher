package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest

internal const val OWN_PACKAGE = "dev.sebesta.dastlauncher"

internal fun runStore(body: suspend LibraryStore.() -> Unit) = runStoreWithDatabase { store, _ -> store.body() }

internal fun runStoreWithDatabase(body: suspend (LibraryStore, LibraryDatabase) -> Unit) = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val database = Room.inMemoryDatabaseBuilder<LibraryDatabase>(context)
        .setQueryCoroutineContext(Dispatchers.Unconfined)
        .build()
    try {
        body(RoomLibraryStore(database, OWN_PACKAGE), database)
    } finally {
        database.close()
    }
}

internal fun app(
    activityClass: String,
    profile: ProfileKind = ProfileKind.Personal,
    packageName: String = "dev.example",
) = LibraryTarget.App(
    AppKey(packageName = packageName, activityClass = activityClass, profile = profile),
)

internal fun shortcut(shortcutId: String, profile: ProfileKind = ProfileKind.Personal) = LibraryTarget.Shortcut(
    ShortcutKey(packageName = "dev.example", shortcutId = shortcutId, profile = profile),
)
