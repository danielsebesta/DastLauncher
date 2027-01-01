package dev.sebesta.dastlauncher.core.designsystem.illustration

enum class Illustration(internal val draw: IllustrationScope.() -> Unit) {
    Welcome({ welcome() }),
    HomeApp({ homeApp() }),
    HomeAppDone({ homeAppDone() }),
    Permissions({ permissions() }),
    Steps({ steps() }),
    NoNotifications({ noNotifications() }),
    NothingFound({ nothingFound() }),
    EmptyFolder({ emptyFolder() }),
    ModesNfc({ modesNfc() }),
    NoHiddenApps({ noHiddenApps() }),
}
