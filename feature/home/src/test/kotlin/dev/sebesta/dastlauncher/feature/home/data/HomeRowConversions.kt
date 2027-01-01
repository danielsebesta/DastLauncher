package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.Folder
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeFavourite
import dev.sebesta.dastlauncher.feature.home.HomeListRow
import dev.sebesta.dastlauncher.feature.home.HomeSection
import dev.sebesta.dastlauncher.feature.home.HomeShortcut

internal fun AppSection.toHomeSection(): HomeSection = HomeSection(label, entries.map(HomeListRow::App))

internal fun List<AppSection>.toHomeSections(): List<HomeSection> = map { it.toHomeSection() }

internal fun AppIndex.favouriteItems(
    rows: List<FavouriteItem>,
    folders: List<Folder>,
    shortcuts: Map<ShortcutKey, HomeShortcut>,
): List<HomeFavourite> = favouriteRows(rows, folders, shortcuts).map { it.first }
