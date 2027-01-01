package dev.sebesta.dastlauncher.feature.settings.modes

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsRadioRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeAutomation
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ScheduleDaysKind
import dev.sebesta.dastlauncher.core.model.automation
import dev.sebesta.dastlauncher.core.model.summaryTokens
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewButton
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.modes.intro.IntroCard
import dev.sebesta.dastlauncher.feature.settings.modes.intro.ModeStarter
import dev.sebesta.dastlauncher.feature.settings.modes.intro.ModesIntro
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsGroup
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsPageColumn
import dev.sebesta.dastlauncher.feature.settings.ui.unindexed
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

@Composable
fun ModesSettingsContent(
    state: ModesUiState,
    onAutomatic: () -> Unit,
    onPinMode: (String) -> Unit,
    onAddMode: () -> Unit,
    onEditMode: (LauncherMode) -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    distracting: List<ModeEntry> = emptyList(),
) {
    SettingsPageColumn(modifier = modifier) {
        if (!state.isLoaded) return@SettingsPageColumn
        val detoxName = stringResource(ModeStarter.Detox.title)
        val offersDetox = !state.showsIntro && state.canAddMode && state.modes.none { it.name == detoxName }
        if (state.showsIntro) {
            ModesIntro(IntroCard.shown(withTag = state.nfcAvailable))
        } else {
            Text(
                text = stringResource(R.string.settings_modes_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.Large),
            )
        }
        if (state.modes.isNotEmpty()) {
            SettingsGroup(stringResource(R.string.settings_modes_group_current)) {
                ModeInUseCards(state = state, onAutomatic = onAutomatic, onPinMode = onPinMode, highlight = highlight)
            }
        }
        SettingsGroup(
            stringResource(
                if (state.showsIntro) R.string.settings_modes_group_start else R.string.settings_modes_group_list,
            ),
        ) {
            SettingsCardGroup {
                if (state.showsIntro) {
                    unindexed(ModeStarter.entries) { starter -> StarterRow(starter, distracting, onEditMode) }
                }
                unindexed(state.modes) { mode ->
                    SettingsNavigationRow(
                        title = mode.name,
                        summary = modeSummary(mode),
                        onClick = { onEditMode(mode) },
                    )
                }
                unindexed {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_modes_add),
                        summary = if (state.canAddMode) null else stringResource(R.string.settings_modes_limit),
                        enabled = state.canAddMode,
                        leadingContent = { Icon(imageVector = Icons.Outlined.Add, contentDescription = null) },
                        highlighted = highlight == SearchableSetting.ModeAdd,
                        onClick = onAddMode,
                    )
                }
            }
        }
        if (offersDetox) {
            SettingsGroup(stringResource(R.string.settings_modes_group_start)) {
                SettingsCardGroup { unindexed { StarterRow(ModeStarter.Detox, distracting, onEditMode) } }
            }
        }
    }
}

@Composable
private fun StarterRow(starter: ModeStarter, distracting: List<ModeEntry>, onStart: (LauncherMode) -> Unit) {
    val name = stringResource(starter.title)
    val draft = remember(starter, name, distracting) {
        starter.draft(UUID.randomUUID().toString(), name, distracting)
    }
    val hides = distracting.size.takeIf { it > 0 }
        ?.let { pluralStringResource(R.plurals.settings_modes_starter_hides, it, it) }
    SettingsNavigationRow(
        title = name,
        summary = listOfNotNull(modeSummary(draft).takeIf { draft.schedule != null || hides == null }, hides)
            .joinToString(" · "),
        leadingContent = { Icon(imageVector = starter.icon, contentDescription = null) },
        onClick = { onStart(draft) },
    )
}

@Composable
private fun ModeInUseCards(
    state: ModesUiState,
    onAutomatic: () -> Unit,
    onPinMode: (String) -> Unit,
    highlight: SearchableSetting?,
) {
    val automaticSummary = state.active.mode
        ?.takeIf { state.manualModeId == null }
        ?.let { stringResource(R.string.settings_modes_summary_active, it.name) }
    val automation = state.modes.automation()
    SettingsCardGroup {
        unindexed {
            SettingsRadioRow(
                title = stringResource(R.string.settings_modes_none),
                summary = stringResource(R.string.settings_modes_none_summary)
                    .takeIf { automation != ModeAutomation.None },
                selected = state.manualModeId == LauncherModes.NO_MODE ||
                    (automation == ModeAutomation.None && state.manualModeId == null),
                highlighted = highlight == SearchableSetting.ModesAutomatic || highlight == SearchableSetting.Modes,
                onClick = { onPinMode(LauncherModes.NO_MODE) },
            )
        }
        unindexed(state.modes) { mode ->
            SettingsRadioRow(
                title = mode.name,
                selected = state.manualModeId == mode.id,
                leadingContent = {
                    ModePreviewButton(mode, source = { previewSource() }, onActivate = onPinMode) { app ->
                        AppIcon(app.id, app.label, size = DastTheme.listDensity.iconSize, desaturated = app.isSuspended)
                    }
                },
                onClick = { onPinMode(mode.id) },
            )
        }
        if (automation != ModeAutomation.None) {
            unindexed {
                SettingsRadioRow(
                    title = stringResource(
                        if (automation == ModeAutomation.DoNotDisturb) {
                            R.string.settings_modes_follow_dnd
                        } else {
                            R.string.settings_modes_follow_schedule
                        },
                    ),
                    summary = automaticSummary,
                    selected = state.manualModeId == null,
                    onClick = onAutomatic,
                )
            }
        }
    }
}

@Composable
internal fun modeSummary(mode: LauncherMode): String {
    val tokens = mode.summaryTokens(ActiveMode(mode = null, activation = ModeActivation.None))
    val days = when (tokens.daysKind) {
        ScheduleDaysKind.EveryDay -> stringResource(R.string.settings_modes_every_day)

        ScheduleDaysKind.Weekdays -> stringResource(R.string.settings_modes_weekdays)

        ScheduleDaysKind.Weekend -> stringResource(R.string.settings_modes_weekend)

        ScheduleDaysKind.Custom -> tokens.customDays.joinToString(", ") { day ->
            DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, Locale.getDefault())
        }

        null -> null
    }
    return when {
        days != null -> stringResource(
            R.string.settings_modes_schedule,
            days,
            formatMinute(tokens.startMinute ?: 0),
            formatMinute(tokens.endMinute ?: 0),
        )

        tokens.followsDoNotDisturb -> stringResource(R.string.settings_modes_dnd)

        tokens.hasNfcTag -> stringResource(R.string.settings_modes_nfc_bound)

        else -> stringResource(mode.deviceTriggerLabel())
    }
}

private fun LauncherMode.deviceTriggerLabel(): Int = when {
    else -> R.string.settings_modes_manual_only
}

@Composable
internal fun formatMinute(minute: Int): String {
    val locale = LocalLocale.current.platformLocale
    val skeleton = if (DateFormat.is24HourFormat(LocalContext.current)) "Hm" else "hm"
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale)
        .format(LocalTime.of(minute / MINUTES_PER_HOUR, minute % MINUTES_PER_HOUR))
}

@Composable
fun ModesAnimatedContent(
    editing: LauncherMode?,
    list: @Composable () -> Unit,
    editor: @Composable (LauncherMode) -> Unit,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val reducedMotion = DastTheme.reducedMotion
    AnimatedContent(
        targetState = editing,
        transitionSpec = {
            if (reducedMotion) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                (fadeIn(effects) + slideInVertically(spatial) { it / SLIDE_DIVISOR }) togetherWith
                    (fadeOut(effects) + slideOutVertically(spatial) { it / SLIDE_DIVISOR })
            }
        },
        label = "modesListEditor",
    ) { target ->
        if (target == null) list() else editor(target)
    }
}

internal fun localeDayOrder(): List<DayOfWeek> {
    val first = java.time.temporal.WeekFields.of(Locale.getDefault()).firstDayOfWeek
    return (0 until DAYS_PER_WEEK).map { first.plus(it.toLong()) }
}

internal const val MINUTES_PER_HOUR: Int = 60
private const val DAYS_PER_WEEK: Int = 7
private const val SLIDE_DIVISOR: Int = 8
