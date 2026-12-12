package dev.sebesta.dastlauncher.feature.home.data

sealed interface HomeAppsSnapshot {
    data object Loading : HomeAppsSnapshot

    data object Failed : HomeAppsSnapshot

    data class Loaded(
        val favourites: List<HomeApp>,
        val sections: List<AppSection>,
    ) : HomeAppsSnapshot
}
