package dev.sebesta.dastlauncher.core.designsystem.theme

/**
 * The family every DastLauncher screen is drawn in (parity C7): the default bundled Allo, the alternative bundled
 * Plus Jakarta Sans, or the platform font.
 *
 * A font file the user picked is not one of these values: while it is set it wins over all three (parity C8).
 *
 * @property key the stable name the setting, the store and the backup format use. It never changes once released;
 *   a value this version does not know reads as [Allo].
 */
enum class LauncherFont(val key: String) {
    Allo("bundled"),
    PlusJakartaSans("plus_jakarta_sans"),
    System("system"),
    ;

    companion object {
        /** The family stored under [key]; [Allo] when nothing is stored or the key is not one this version knows. */
        fun fromKey(key: String?): LauncherFont = entries.firstOrNull { it.key == key } ?: Allo
    }
}
