package dev.sebesta.dastlauncher.data.notifications

internal class NotificationLabels {
    private val labels = HashMap<Pair<String, String>, String>()

    fun of(packageName: String, profileId: String, lookUp: () -> String): String =
        labels.getOrPut(packageName to profileId, lookUp)
}
