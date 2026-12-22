package dev.sebesta.dastlauncher.feature.settings.whatsnew

internal object WhatsNewPolicy {
    fun unread(lastSeen: Int?, current: Int, versions: List<Int>): List<Int> {
        val known = versions.filter { it <= current }.sortedDescending()
        return if (lastSeen == null) known.filter { it == current } else known.filter { it > lastSeen }
    }
}
