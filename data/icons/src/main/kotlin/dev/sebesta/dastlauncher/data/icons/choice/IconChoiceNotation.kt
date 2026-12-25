package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice

object IconChoiceNotation {
    fun write(choice: PerAppIconChoice): String? =
        if (isPortable(choice)) IconChoiceCodec.encode(choice) else null

    fun read(notation: String): PerAppIconChoice? =
        IconChoiceCodec.decode(notation)?.takeIf(::isPortable)

    fun isPortable(choice: PerAppIconChoice): Boolean =
        choice !is PerAppIconChoice.PickedImage && choice != PerAppIconChoice.Automatic
}
