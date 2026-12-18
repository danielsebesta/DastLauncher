package dev.sebesta.dastlauncher.data.search.action

/**
 * An action a whole query asks for, parsed but never run here: the host shows it as a result row and only
 * the user's tap runs it, through the same intents a button would use. Parsing is deterministic — the same
 * text always gives the same action — and a text that is not exactly one of these shapes gives none, so an
 * app whose name merely contains "timer" is never shadowed by a half-understood command.
 */
sealed interface QueryAction {

    /** Set an alarm for [hour]:[minute] (24-hour), optionally labelled. The host opens the clock app's flow. */
    data class SetAlarm(val hour: Int, val minute: Int, val label: String? = null) : QueryAction

    /** Start a countdown of [durationSeconds], optionally labelled. */
    data class SetTimer(val durationSeconds: Long, val label: String? = null) : QueryAction

    /** Turn the flashlight on or off; [on] null is the bare word, which the host reads as "toggle/show". */
    data class Flashlight(val on: Boolean?) : QueryAction

    /**
     * Do-not-disturb on or off ([on] null: the bare phrase), optionally for [durationMinutes]. Android only
     * lets an app change this with notification-policy access, so the host may have to open settings instead;
     * the parser does not promise the switch itself.
     */
    data class DoNotDisturb(val on: Boolean?, val durationMinutes: Int? = null) : QueryAction

    /**
     * Call [target] as written — a contact name to resolve or a number. The host opens the dialler or the
     * contact's call action after the tap; nothing here dials by itself.
     */
    data class Call(val target: String) : QueryAction
}
