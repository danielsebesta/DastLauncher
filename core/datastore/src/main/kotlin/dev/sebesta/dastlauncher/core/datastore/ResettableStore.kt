package dev.sebesta.dastlauncher.core.datastore

/**
 * One place DastLauncher keeps data across process starts: a DataStore file, a database or a preferences file.
 *
 * The install-ID guard empties every registered store before anything reads storage, on a fresh install and when the
 * data came from another install (settings rules 66–68). A store the guard does not know about would keep another
 * install's data, so **every new persistent store must register itself**. `StoreRegistrationTest` fails when one does
 * not.
 *
 * To register a store, contribute one binding to the set from the Hilt module of the module that owns the store, with
 * the factory that matches its kind and the same name constant the store itself is created with:
 *
 * ```
 * @Provides
 * @IntoSet
 * fun webEngineResettableStore(@ApplicationContext context: Context): ResettableStore =
 *     ResettableStores.dataStore(WEB_ENGINE_STORE, context.webEngineStore)
 * ```
 *
 * The module needs `implementation(project(":core:datastore"))`. Use [ResettableStores.dataStore],
 * [ResettableStores.database] or [ResettableStores.sharedPreferences]; implement this interface by hand only for a
 * store of another kind, and then declare its [name] from the same constant the store is created with.
 */
interface ResettableStore {
    /** The DataStore, database or preferences name the store is created with, as written in its source. */
    val name: String

    /**
     * Deletes everything the store holds. It runs before any reader of the store exists, so it needs no coordination
     * with one, and it must leave the store usable and empty.
     */
    suspend fun reset()
}
