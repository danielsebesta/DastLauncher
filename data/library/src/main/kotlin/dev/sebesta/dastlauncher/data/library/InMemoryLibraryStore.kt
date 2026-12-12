package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room

/**
 * A store over a fresh in-memory database. A surface's tests use it to check that what it writes is what the real store
 * keeps, without touching the file the app uses.
 */
fun inMemoryLibraryStore(context: Context): LibraryStore =
    RoomLibraryStore(Room.inMemoryDatabaseBuilder<LibraryDatabase>(context).build(), context.packageName)
