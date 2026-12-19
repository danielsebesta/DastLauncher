package dev.sebesta.dastlauncher.data.library

import android.content.Context
import androidx.room3.Room

fun inMemoryLibraryStore(context: Context): LibraryStore =
    RoomLibraryStore(Room.inMemoryDatabaseBuilder<LibraryDatabase>(context).build(), context.packageName)
