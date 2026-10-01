package com.systempulse.app.engine

import kotlin.math.roundToLong

/**
 * Locale-independent rounding. String.format("%.2f").toDouble() throws in locales
 * that use a comma decimal separator (de, fr, id, tr, ru, ...).
 */
internal fun Double.roundTo(decimals: Int): Double {
    if (isNaN() || isInfinite()) return 0.0
    var factor = 1.0
    repeat(decimals) { factor *= 10 }
    return (this * factor).roundToLong() / factor
}
