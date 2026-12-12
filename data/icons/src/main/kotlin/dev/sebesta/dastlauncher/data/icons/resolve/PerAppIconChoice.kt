package dev.sebesta.dastlauncher.data.icons.resolve

/**
 * The icon a person picked for one launcher activity, or [Automatic] when nothing is stored.
 *
 * A pack drawable or picked image is used only when [PackDrawable.loads] or [PickedImage.loads] is
 * true. A file that cannot be loaded is kept by the caller and is not a result here.
 */
internal sealed interface PerAppIconChoice {
    data object Automatic : PerAppIconChoice

    /** Platform icon, including its monochrome layer when the switch is on. Packs are not consulted. */
    data object AppIcon : PerAppIconChoice

    data class PackDrawable(
        val packPackage: String,
        val drawableName: String,
        val loads: Boolean,
        val themed: Boolean = false,
    ) : PerAppIconChoice

    data class PickedImage(
        val loads: Boolean,
    ) : PerAppIconChoice
}
