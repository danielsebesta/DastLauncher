package dev.sebesta.dastlauncher.feature.home.data

/** Sample apps for previews and tests. Czech letters are included so the rail's widest case can be seen. */
internal object PreviewData {
    private val labels = listOf(
        "Alarm", "Aplikace", "Banka", "Browser", "Calendar", "Camera", "Chat", "Clock", "Čtečka", "Docs", "Drive",
        "Email", "Files", "Fotky", "Gallery", "Hodiny", "Hry", "Maps", "Messages", "Music", "News", "Notes", "Phone",
        "Photos", "Řidič", "Settings", "Spotify", "Šachy", "Tasks", "Translate", "Videos", "Weather", "Zprávy",
        "Žabka", "1Password",
    )

    val apps: List<HomeApp> = labels.map { label ->
        HomeApp(AppKey("preview.${label.lowercase()}", "Main", profileSerial = 0), label)
    }

    val favourites: List<HomeApp> = listOf("Phone", "Messages", "Browser", "Camera", "Maps", "Music").map { label ->
        apps.first { it.label == label }.copy(isFavourite = true)
    }

    val sections: List<AppSection> = sectionApps(apps)

    val loaded = HomeAppsSnapshot.Loaded(favourites, sections)
}
