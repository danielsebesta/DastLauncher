package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeActivation
import dev.sebesta.dastlauncher.core.model.ModeEditorRules
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.core.model.ScheduleDaysKind
import dev.sebesta.dastlauncher.core.model.summaryTokens
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

/*
 * Modes settings: list, then editor. Registration is one SettingSection.Modes
 * entry after Home with every row in SearchableSetting (fresh settings tree
 * owns that registry; see README). App picking reuses the existing picker in
 * multi-select through the callbacks below: private entries are absent there
 * and work entries badged, as elsewhere, and this screen never sees a
 * private entry to offer.
 *
 * Motion: settings stay calm on the standard scheme; the list/editor swap
 * uses its spatial spring and an effects fade, reduced motion snaps through
 * the same scheme. Nothing linear, no invented tween. Rows are single
 * focus targets with state in the label; summaries wrap at 200% font and
 * the Active marker is check text, never colour alone. The swap slides
 * vertically, so RTL needs no mirrored variant; padding is start/end based.
 *
 * Search: every row here is a [SearchableSetting] on SettingsPage.Modes.
 * [highlight] is the row a search result pointed at (already resolved by
 * [ModesNavigation] so it names a row that is shown); it plates that row in
 * addition to, never instead of, the Active text.
 */

@Composable
fun ModesSettingsContent(
    state: ModesUiState,
    onAutomatic: () -> Unit,
    onPinMode: (String) -> Unit,
    onAddMode: () -> Unit,
    onEditMode: (LauncherMode) -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
) {
    val automaticTitle = stringResource(R.string.settings_modes_automatic)
    val automaticLabel = if (state.manualModeId == null) {
        "$automaticTitle, ${stringResource(R.string.settings_modes_active)}"
    } else {
        automaticTitle
    }
    Column(modifier.verticalScroll(rememberScrollState())) {
        SettingsNavigationRow(
            title = automaticTitle,
            summary = if (state.manualModeId == null) {
                stringResource(R.string.settings_modes_active)
            } else {
                null
            },
            highlighted = state.manualModeId == null ||
                highlight == SearchableSetting.ModesAutomatic ||
                highlight == SearchableSetting.Modes,
            modifier = Modifier.semantics {
                contentDescription = automaticLabel
            },
            onClick = onAutomatic,
        )
        if (state.modes.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_modes_empty),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        state.modes.forEach { mode ->
            ModeListRow(
                mode = mode,
                active = state.active,
                onEdit = { onEditMode(mode) },
                onPin = { onPinMode(mode.id) },
            )
        }
        SettingsNavigationRow(
            title = stringResource(R.string.settings_modes_add),
            summary = if (state.canAddMode) null else stringResource(R.string.settings_modes_limit),
            enabled = state.canAddMode,
            // An editor search result with no mode yet points here: adding is the way to that row.
            highlighted = highlight == SearchableSetting.ModeAdd,
            onClick = onAddMode,
        )
    }
}

@Composable
private fun ModeListRow(
    mode: LauncherMode,
    active: ActiveMode,
    onEdit: () -> Unit,
    onPin: () -> Unit,
) {
    val summary = modeSummary(mode, active)
    val label = if (summary.isBlank()) mode.name else "${mode.name}, $summary"
    Column {
        SettingsNavigationRow(
            title = mode.name,
            summary = summary,
            highlighted = active.mode?.id == mode.id,
            modifier = Modifier.semantics { contentDescription = label },
            onClick = onEdit,
        )
        if (active.mode?.id != mode.id) {
            TextButton(onClick = onPin, modifier = Modifier.padding(start = 8.dp)) {
                Text(stringResource(R.string.settings_modes_pin))
            }
        }
    }
}

/** "Weekdays 09:00–17:00 · NFC tag · Active, schedule" / "Manual only", localised from summary tokens. */
@Composable
@Suppress("CyclomaticComplexMethod")
fun modeSummary(mode: LauncherMode, active: ActiveMode): String {
    val tokens = mode.summaryTokens(active)
    val parts = mutableListOf<String>()
    if (tokens.daysKind == null) {
        parts += stringResource(R.string.settings_modes_manual_only)
    } else {
        val days = when (tokens.daysKind) {
            ScheduleDaysKind.EveryDay -> stringResource(R.string.settings_modes_every_day)

            ScheduleDaysKind.Weekdays -> stringResource(R.string.settings_modes_weekdays)

            ScheduleDaysKind.Weekend -> stringResource(R.string.settings_modes_weekend)

            ScheduleDaysKind.Custom -> tokens.customDays.joinToString(", ") { day ->
                DayOfWeek.of(day).getDisplayName(TextStyle.SHORT, Locale.getDefault())
            }

            null -> ""
        }
        val start = formatMinute(tokens.startMinute ?: 0)
        val end = formatMinute(tokens.endMinute ?: 0)
        parts += if (tokens.overnight) {
            stringResource(R.string.settings_modes_schedule_overnight, days, start, end)
        } else {
            stringResource(R.string.settings_modes_schedule, days, start, end)
        }
    }
    if (tokens.hasNfcTag) parts += stringResource(R.string.settings_modes_nfc_bound)
    if (tokens.isActive) {
        parts += stringResource(
            when (tokens.activation) {
                ModeActivation.Manual -> R.string.settings_modes_active_manual
                ModeActivation.Nfc -> R.string.settings_modes_active_nfc
                ModeActivation.Schedule -> R.string.settings_modes_active_schedule
                ModeActivation.None -> R.string.settings_modes_active
            },
        )
    }
    return parts.joinToString(" · ")
}

private fun formatMinute(minute: Int): String =
    "%02d:%02d".format(minute / MINUTES_PER_HOUR, minute % MINUTES_PER_HOUR)

/**
 * The mode editor. [onPickFavourites]/[onPickHide] open the existing app
 * picker; [onChooseWallpaper] the system picker; [onBindTag] shows the
 * waiting sheet and foreground-dispatches NFC. All edits are local until
 * Save, so leaving without saving changes nothing.
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
@Suppress("CyclomaticComplexMethod", "LongMethod")
fun ModeEditorContent(
    draft: LauncherMode,
    onDraftChange: (LauncherMode) -> Unit,
    activeModeId: String?,
    nfcAvailable: Boolean,
    onPickFavourites: (LauncherMode) -> Unit,
    onPickHide: (LauncherMode) -> Unit,
    onChooseWallpaper: (LauncherMode) -> Unit,
    onBindTag: (LauncherMode) -> Unit,
    onSave: (LauncherMode) -> Unit,
    onDelete: (LauncherMode) -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
) {
    // The draft is hoisted to the page so a picker result (apps, wallpaper, tag) can write back
    // into it; every write goes through ModesNavigation.sanitiseDraft, so a picker can never
    // hand this editor a Private Space entry to save. Nothing is stored until Save.
    fun update(next: LauncherMode) = onDraftChange(ModesNavigation.sanitiseDraft(next))
    var confirmDelete by remember { mutableStateOf(false) }
    var pickingStart by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = draft.name,
            onValueChange = { update(draft.copy(name = it.take(LauncherMode.MAX_NAME_LENGTH))) },
            label = { Text(stringResource(R.string.settings_mode_name)) },
            singleLine = true,
            supportingText = if (ModeEditorRules.showNameCounter(draft.name)) {
                {
                    Text(
                        stringResource(
                            R.string.settings_mode_name_counter,
                            draft.name.length,
                            LauncherMode.MAX_NAME_LENGTH,
                        ),
                    )
                }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )
        SettingsNavigationRow(
            title = stringResource(R.string.settings_mode_favourites),
            summary = stringResource(R.string.settings_mode_apps_count, draft.favourites.size),
            highlighted = highlight == SearchableSetting.ModeFavourites,
            onClick = { onPickFavourites(draft) },
        )
        SettingsNavigationRow(
            title = stringResource(R.string.settings_mode_hidden),
            summary = stringResource(R.string.settings_mode_apps_count, draft.hidden.size),
            highlighted = highlight == SearchableSetting.ModeHidden,
            onClick = { onPickHide(draft) },
        )
        SettingsNavigationRow(
            title = stringResource(R.string.settings_mode_wallpaper),
            summary = if (draft.wallpaperRef == null) {
                stringResource(R.string.settings_mode_wallpaper_none)
            } else {
                stringResource(R.string.settings_mode_wallpaper_set)
            },
            highlighted = highlight == SearchableSetting.ModeWallpaper,
            onClick = { onChooseWallpaper(draft) },
        )
        if (draft.wallpaperRef != null) {
            TextButton(onClick = { update(draft.copy(wallpaperRef = null)) }) {
                Text(stringResource(R.string.settings_mode_wallpaper_clear))
            }
        }

        Text(stringResource(R.string.settings_mode_schedule), style = MaterialTheme.typography.titleMedium)
        val schedule = draft.schedule
        if (schedule == null) {
            Text(stringResource(R.string.settings_mode_schedule_none))
            TextButton(
                onClick = {
                    update(
                        draft.copy(
                            schedule = WEEKDAY_OFFICE_HOURS,
                        ),
                    )
                },
            ) { Text(stringResource(R.string.settings_mode_schedule_add)) }
        } else {
            // Day chips in locale order, ISO values; they wrap to two rows at 200% font.
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                localeDayOrder().forEach { day ->
                    FilterChip(
                        selected = day.value in schedule.days,
                        onClick = {
                            val days = if (day.value in schedule.days) {
                                schedule.days - day.value
                            } else {
                                schedule.days + day.value
                            }
                            update(
                                draft.copy(
                                    schedule = if (days.isEmpty()) null else schedule.copy(days = days),
                                ),
                            )
                        },
                        label = { Text(day.getDisplayName(TextStyle.SHORT, LocalConfiguration.current.locales[0])) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { pickingStart = true }) {
                    Text(
                        "${stringResource(
                            R.string.settings_mode_schedule_start,
                        )} ${formatMinute(schedule.startMinute)}",
                    )
                }
                TextButton(onClick = { pickingStart = false }) {
                    Text("${stringResource(R.string.settings_mode_schedule_end)} ${formatMinute(schedule.endMinute)}")
                }
            }
            if (schedule.endMinute <= schedule.startMinute) {
                Text(
                    stringResource(
                        R.string.settings_modes_schedule_overnight,
                        "",
                        formatMinute(schedule.startMinute),
                        formatMinute(schedule.endMinute),
                    ).trim(),
                )
            }
            TextButton(onClick = { update(draft.copy(schedule = null)) }) {
                Text(stringResource(R.string.settings_mode_schedule_clear))
            }
        }

        if (nfcAvailable) {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_mode_nfc),
                summary = if (draft.nfcTagId == null) {
                    stringResource(R.string.settings_mode_nfc_bind)
                } else {
                    stringResource(R.string.settings_mode_nfc_bound)
                },
                highlighted = highlight == SearchableSetting.ModeNfc,
                onClick = { onBindTag(draft) },
            )
            if (draft.nfcTagId != null) {
                TextButton(onClick = { update(draft.copy(nfcTagId = null)) }) {
                    Text(stringResource(R.string.settings_mode_nfc_unbind))
                }
            }
        }

        Button(
            onClick = { onSave(draft.sanitised()) },
            enabled = ModeEditorRules.isSaveableName(draft.name),
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.settings_mode_save)) }

        TextButton(
            onClick = {
                if (ModeEditorRules.deleteNeedsConfirmation(draft, activeModeId)) {
                    confirmDelete = true
                } else {
                    onDelete(draft)
                }
            },
        ) { Text(stringResource(R.string.settings_mode_delete)) }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            text = {
                Text(
                    stringResource(
                        if (draft.id == activeModeId) {
                            R.string.settings_mode_delete_active
                        } else {
                            R.string.settings_mode_delete_scheduled
                        },
                        draft.name,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDelete(draft)
                }) {
                    Text(stringResource(R.string.settings_mode_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }

    pickingStart?.let { isStart ->
        val schedule = draft.schedule ?: return@let
        val minute = if (isStart) schedule.startMinute else schedule.endMinute
        val pickerState = rememberTimePickerState(
            initialHour = minute / MINUTES_PER_HOUR,
            initialMinute = minute % MINUTES_PER_HOUR,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { pickingStart = null },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = pickerState.hour * MINUTES_PER_HOUR + pickerState.minute
                        update(
                            draft.copy(
                                schedule = if (isStart) {
                                    schedule.copy(startMinute = picked)
                                } else {
                                    schedule.copy(endMinute = picked)
                                },
                            ),
                        )
                        pickingStart = null
                    },
                ) { Text(stringResource(R.string.settings_mode_save)) }
            },
            dismissButton = {
                TextButton(onClick = { pickingStart = null }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}

/** List/editor swap on the standard scheme's springs; reduced motion snaps via the scheme itself. */
@Composable
fun ModesAnimatedContent(
    editing: LauncherMode?,
    list: @Composable () -> Unit,
    editor: @Composable (LauncherMode) -> Unit,
) {
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = editing,
        transitionSpec = {
            (fadeIn(effects) + slideInVertically(spatial) { it / SLIDE_DIVISOR }) togetherWith
                (fadeOut(effects) + slideOutVertically(spatial) { it / SLIDE_DIVISOR })
        },
        label = "modesListEditor",
    ) { target ->
        if (target == null) list() else editor(target)
    }
}

/** Radio row for the home-menu switcher (D9): Automatic plus modes, state in the label. */
@Composable
fun ModeSwitcherRow(
    title: String,
    summary: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .semantics { contentDescription = listOfNotNull(title, summary).joinToString(", ") },
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.padding(start = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (summary != null) Text(summary, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun localeDayOrder(): List<DayOfWeek> {
    val first = java.time.temporal.WeekFields.of(Locale.getDefault()).firstDayOfWeek
    return (0 until DAYS_PER_WEEK).map { first.plus(it.toLong()) }
}

private const val MINUTES_PER_HOUR: Int = 60
private const val DAYS_PER_WEEK: Int = 7
private const val SLIDE_DIVISOR: Int = 8

/** Monday to Friday, 09:00 to 17:00: the one-tap schedule the editor offers. */
private val WEEKDAY_OFFICE_HOURS = ModeSchedule(
    days = setOf(1, 2, 3, 4, 5),
    startMinute = 9 * MINUTES_PER_HOUR,
    endMinute = 17 * MINUTES_PER_HOUR,
)
