package dev.sebesta.dastlauncher.core.designsystem.illustration

enum class Illustration(internal val draw: IllustrationScope.() -> Unit) {
    Welcome({ welcome() }),
    HomeApp({ homeApp() }),
    HomeAppDone({ homeAppDone() }),
    Permissions({ permissions() }),
    RestrictedSettings({ restrictedSettings() }),
    WhatsNew({ whatsNew() }),
    Backup({ backup() }),
    Steps({ steps() }),
    NoNotifications({ noNotifications() }),
    NothingFound({ nothingFound() }),
    EmptyFolder({ emptyFolder() }),
    ModesOverview({ modesOverview() }),
    ModesCustomize({ modesCustomize() }),
    ModesSchedule({ modesSchedule() }),
    ModesNfc({ modesNfc() }),
    NoHiddenApps({ noHiddenApps() }),
}
