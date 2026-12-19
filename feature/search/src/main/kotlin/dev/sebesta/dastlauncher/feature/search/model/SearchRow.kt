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

    data class Contact(
        val lookupUri: String,
        val name: String,
        val number: String?,
        val usageKey: UsageKey?,
        val photoUri: String? = null,
        val photoId: String? = null,
    ) : SearchRow {
        override val key: String get() = "contact:$lookupUri"

        override fun toString(): String = "Contact(redacted, usageKey=$usageKey)"
    }

    data class Shortcut(
        val shortcutId: String,
        val label: String,
        val appLabel: String,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "shortcut:$shortcutId"
    }

    data class Settings(
        val id: String,
        val label: String,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "setting:$id"
    }

    data class SystemSetting(
        val id: String,
        val label: String,
        val subtitle: String?,
        val usageKey: UsageKey?,
    ) : SearchRow {
        override val key: String get() = "system-setting:$id"
    }

    data class PrivateSpace(
        val id: String,
        val label: String,
    ) : SearchRow {
        override val key: String get() = "private-space:$id"
    }

    data class Command(val command: SearchCommand) : SearchRow {
        override val key: String get() = "command:${command.id}"
    }

    data class Calculation(val result: CalculatorResult) : SearchRow {
        override val key: String get() = CALCULATOR_KEY
    }

    data class Conversion(val result: ConversionResult) : SearchRow {
        override val key: String get() = CONVERTER_KEY
    }

    data class TimeZone(val result: TimeZoneResult) : SearchRow {
        override val key: String get() = TIME_ZONE_KEY
    }

    data class DateOffset(val result: DateOffsetResult) : SearchRow {
        override val key: String get() = DATE_OFFSET_KEY
    }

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
