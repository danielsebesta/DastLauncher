package dev.sebesta.dastlauncher.data.media

/**
 * Replaces the whole marked set at once, for backup import. Separate from [MusicAppRepository] so the per-app
 * marking API and its callers stay unchanged; like [MusicAppRepository.setMarked], nothing about Private Space
 * apps may be persisted, so implementations drop every package without an installed non-private entry.
 */
interface MusicAppPackageWriter {
    /**
     * Replaces the marked packages with [packages], keeping only those of installed non-private apps. A package
     * the app index does not know (uninstalled, or Private Space only) is dropped rather than stored.
     */
    suspend fun replaceMarkedPackages(packages: Set<String>)
}
