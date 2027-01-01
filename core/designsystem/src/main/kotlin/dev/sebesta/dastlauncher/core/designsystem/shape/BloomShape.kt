@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.shape

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath

enum class BloomPetals { Burst, Flower, Cookie }

class BloomShape(petals: BloomPetals) {
    private val morph = Morph(MaterialShapes.Circle, petals.polygon())
    private val path = Path()

    fun unitPath(openness: Float): Path {
        morph.toPath(openness.coerceIn(0f, 1f), path.asAndroidPath())
        return path
    }
}

private fun BloomPetals.polygon() = when (this) {
    BloomPetals.Burst -> MaterialShapes.SoftBurst
    BloomPetals.Flower -> MaterialShapes.Flower
    BloomPetals.Cookie -> MaterialShapes.Cookie9Sided
}
