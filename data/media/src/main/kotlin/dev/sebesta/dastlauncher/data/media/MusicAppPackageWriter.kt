package dev.sebesta.dastlauncher.data.media

interface MusicAppPackageWriter {
    suspend fun replaceMarkedPackages(packages: Set<String>)
}
