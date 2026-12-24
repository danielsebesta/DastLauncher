package dev.sebesta.dastlauncher.feature.settings.modes.intro

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class IntroCard(
    val illustration: Illustration,
    @param:StringRes val title: Int,
    @param:StringRes val text: Int,
) {
    Overview(Illustration.ModesOverview, R.string.settings_modes_intro_title, R.string.settings_modes_intro_text),
    Calm(Illustration.ModesCustomize, R.string.settings_modes_card_calm, R.string.settings_modes_card_calm_text),
    Schedule(
        Illustration.ModesSchedule,
        R.string.settings_modes_card_schedule,
        R.string.settings_modes_card_schedule_text,
    ),
    Tag(Illustration.ModesNfc, R.string.settings_modes_card_tag, R.string.settings_modes_card_tag_text),
    ;

    companion object {
        fun shown(withTag: Boolean): List<IntroCard> = if (withTag) entries else entries - Tag
    }
}
