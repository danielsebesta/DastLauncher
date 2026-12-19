package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.HiddenLevel
import dev.sebesta.dastlauncher.data.search.command.SearchCommand
import dev.sebesta.dastlauncher.data.search.tools.CalculatorResult
import dev.sebesta.dastlauncher.data.search.tools.ConversionResult
import dev.sebesta.dastlauncher.data.search.tools.DateOffsetResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneDifferenceResult
import dev.sebesta.dastlauncher.data.search.tools.TimeZoneResult
import dev.sebesta.dastlauncher.data.usage.UsageKey

/** One row of a block, as the screen draws it. [key] is stable across runs, for the list and for the best match. */
@Immutable
internal sealed interface SearchRow {
    val key: String

    data class App(
        val appId: AppEntryId,
        val label: String,
        val profile: ProfileKind,
        val availability: Availability,
        val hidden: HiddenLevel = HiddenLevel.Everywhere,
    ) : SearchRow {
        override val key: String get() = "app:${appId.profileSerial}/${appId.packageName}/${appId.activityName}"
    }

    /** A contact found by name. [lookupUri] is what the contacts app opens; [usageKey] counts the opening. */
    data class Contact(
        val lookupUri: String,
        val name: String,
        val number: String?,
        val usageKey: UsageKey?,
        val photoUri: String? = null,
        val photoId: String? = null,
    ) : SearchRow {
        override val key: String get() = "contact:$lookupUri"

        /**
         * A name, a number and the lookup URI stay out of every log line, crash report and test message the way the
         * notifications spec asks (rule 36, search spec rule 72).
         */
        override fun toString(): String = "Contact(redacted, usageKey=$usageKey)"
    }

    /** A shortcut of another app. [shortcutId] is the id the search provider gave, which starts the shortcut. */
    data class Shortcut(
        val shortcutId: String,
        val label: String,
        val appLabel: String,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "shortcut:$shortcutId"
    }

    /** DastLauncher's own settings: the route no setting can turn off (settings spec rule 13). */
    data class Settings(
        val id: String,
        val label: String,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "setting:$id"
    }

    /**
     * A device settings screen (search spec rule 11): [id] is what the system settings opener routes on and [subtitle]
     * says "Settings", the way the device's own Settings app labels a page.
     */
    data class SystemSetting(
        val id: String,
        val label: String,
        val subtitle: String?,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "system-setting:$id"
    }

    /**
     * The synthetic Private Space row (app index rule 55): [id] is `private-space-unlock` or
     * `private-space-setup`, which is what opening it routes on. It stands for no app, so it carries no icon,
     * badge or usage key.
     */
    data class PrivateSpace(
        val id: String,
        val label: String,
    ) : SearchRow {
        override val key: String get() = "private-space:$id"
    }

    /** A launcher command from a query that starts with "/"; it runs only after the user confirms (parity S12). */
    data class Command(val command: SearchCommand) : SearchRow {
        override val key: String get() = "command:${command.id}"
    }

    data class Calculation(val result: CalculatorResult) : SearchRow {
        override val key: String get() = CALCULATOR_KEY
    }

    /** [ConversionResult.quantity] echoes the input above the lines, the way the calculator echoes its expression. */
    data class Conversion(val result: ConversionResult) : SearchRow {
        override val key: String get() = CONVERTER_KEY
    }

    data class TimeZone(val result: TimeZoneResult) : SearchRow {
        override val key: String get() = TIME_ZONE_KEY
    }

    /** The answer to a date question, such as "in 30 days" or "days until 2026-12-24". */
    data class DateOffset(val result: DateOffsetResult) : SearchRow {
        override val key: String get() = DATE_OFFSET_KEY
    }

    /** How far apart two time zones are right now, echoing the question above the answer. */
    data class TimeZoneDifference(val result: TimeZoneDifferenceResult) : SearchRow {
        override val key: String get() = TIME_ZONE_DIFFERENCE_KEY
    }

    companion object {
        const val CALCULATOR_KEY = "tool:calculator"
        const val CONVERTER_KEY = "tool:converter"
        const val TIME_ZONE_KEY = "tool:timezone"
        const val DATE_OFFSET_KEY = "tool:date-offset"
        const val TIME_ZONE_DIFFERENCE_KEY = "tool:timezone-difference"
    }
}
