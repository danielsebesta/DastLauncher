package dev.sebesta.dastlauncher.feature.widgets.picker

import android.icu.text.Collator
import android.icu.text.RuleBasedCollator
import java.util.Locale

internal fun widgetLabelCollator(locale: Locale): Collator = Collator.getInstance(locale).apply {
    (this as? RuleBasedCollator)?.numericCollation = true
}.freeze()
