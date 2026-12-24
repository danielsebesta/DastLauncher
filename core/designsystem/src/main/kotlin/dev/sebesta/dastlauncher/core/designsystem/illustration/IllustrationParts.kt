@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

internal fun IllustrationScope.flower() =
    scallop(Offset(500f, 500f), radius = 399f, wave = 14f, lobes = 16, color = colors.warm)

internal fun IllustrationScope.backdrop() {
    circle(691f, 324f, 198f, colors.soft)
    circle(327f, 691f, 198f, colors.soft)
    fill(colors.soft) {
        moveTo(551f, 184f)
        lineTo(831f, 464f)
        lineTo(467f, 831f)
        lineTo(187f, 551f)
        close()
    }
}

internal fun IllustrationScope.phone(screen: IllustrationScope.() -> Unit = {}) {
    box(PhoneBody, PHONE_CORNER, colors.soft)
    screen()
    box(Rect(453f, 231f, 546f, 260f), corner = 14f, color = colors.strong)
    frame(PhoneBody, PHONE_CORNER, PHONE_FRAME, colors.line)
}

internal fun IllustrationScope.launcherPhone() = phone {
    clock()
    favourites()
    rail()
    searchButton()
}

internal fun IllustrationScope.clock() {
    box(Rect(382f, 331f, 512f, 387f), corner = 11f, color = colors.line)
    box(Rect(382f, 400f, 474f, 417f), corner = 8f, color = colors.line)
}

internal fun IllustrationScope.favourites(top: Float = 514f, widths: List<Float> = listOf(70f, 70f, 70f)) {
    widths.forEachIndexed { row, width ->
        val y = top + row * ROW_STEP
        scallop(Offset(401f, y), radius = 18f, wave = 1.6f, lobes = 9, color = colors.strong)
        box(Rect(434f, y - 8.5f, 434f + width, y + 8.5f), corner = 8.5f, color = colors.strong)
    }
}

internal fun IllustrationScope.rail() =
    box(Rect(607f, 343f, 616f, 632f), corner = 4.5f, color = colors.line)

internal fun IllustrationScope.searchButton() =
    scallop(Offset(590f, 736f), radius = 24.5f, wave = 2f, lobes = 11, color = colors.strong)

private val PhoneBody = Rect(343f, 198f, 656f, 801f)
private const val PHONE_CORNER = 46f
private const val PHONE_FRAME = 17f
private const val ROW_STEP = 55.5f
